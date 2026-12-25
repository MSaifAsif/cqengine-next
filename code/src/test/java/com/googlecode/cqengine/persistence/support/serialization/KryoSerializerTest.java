/*
 * Copyright 2025 Saif Asif
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.googlecode.cqengine.persistence.support.serialization;

import org.junit.Test;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

/**
 * Unit tests for {@link KryoSerializer}.
 *
 * @author npgall
 */
public class KryoSerializerTest {

    @Test
    public void testPositiveSerializability() {
        KryoSerializer.validateObjectIsRoundTripSerializable(new KryoSerializablePojo(1));
    }

    @Test
    public void testReadKryoReleaseCandidateData() {
        KryoSerializer<KryoSerializablePojo> serializer =
                new KryoSerializer<>(KryoSerializablePojo.class, PersistenceConfig.DEFAULT_CONFIG);
        // Serialized by CQEngine with Kryo 5.0.0-RC1 for a POJO whose only field is the integer 42.
        assertEquals(new KryoSerializablePojo(42), serializer.deserialize(new byte[]{1, 84}));
    }

    @Test
    public void testSharedReferencesInCollectionWrappers() {
        KryoSerializer<Object> serializer = new KryoSerializer<>(Object.class, POLYMORPHIC_CONFIG);
        KryoSerializablePojo pojo = new KryoSerializablePojo(42);
        List<KryoSerializablePojo> pair = Arrays.asList(pojo, pojo);
        for (List<KryoSerializablePojo> list : Arrays.asList(pair, Collections.unmodifiableList(pair),
                Collections.synchronizedList(pair))) {
            List<?> restored = (List<?>) serializer.deserialize(serializer.serialize(list));
            assertEquals(list, restored);
            assertSame(restored.get(0), restored.get(1));
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testNegativeSerializability() {
        KryoSerializer.validateObjectIsRoundTripSerializable(new NonKryoSerializablePojo(1));
    }

    @Test(expected = IllegalStateException.class)
    public void testValidateObjectEquality() {
        KryoSerializer.validateObjectEquality(1, 2);
    }

    @Test(expected = IllegalStateException.class)
    public void testValidateHashCodeEquality() {
        KryoSerializer.validateHashCodeEquality(1, 2);
    }

    @Test(expected = IllegalStateException.class)
    public void testPolymorphicSerialization_WithNonPolymorphicConfig() {
        KryoSerializer.validateObjectIsRoundTripSerializable(1, Number.class, PersistenceConfig.DEFAULT_CONFIG);
    }

    @Test
    public void testPolymorphicSerialization_WithPolymorphicConfig() {
        KryoSerializer.validateObjectIsRoundTripSerializable(1, Number.class, POLYMORPHIC_CONFIG);
    }

    @SuppressWarnings("unused")
    static class KryoSerializablePojo {
        int i;
        KryoSerializablePojo() {
        }
        KryoSerializablePojo(int i) {
            this.i = i;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof KryoSerializablePojo)) return false;

            KryoSerializablePojo that = (KryoSerializablePojo) o;

            return i == that.i;
        }

        @Override
        public int hashCode() {
            return i;
        }
    }

    @SuppressWarnings("unused")
    static class NonKryoSerializablePojo {
        int i;
        NonKryoSerializablePojo() {
            throw new IllegalStateException("Intentional exception");
        }
        NonKryoSerializablePojo(int i) {
            this.i = i;
        }
    }

    PersistenceConfig POLYMORPHIC_CONFIG = new PersistenceConfig() {

        @Override
        public Class<? extends Annotation> annotationType() {
            return PersistenceConfig.class;
        }

        @Override
        public Class<? extends PojoSerializer> serializer() {
            return KryoSerializer.class;
        }

        @Override
        public boolean polymorphic() {
            return true;
        }
    };
}