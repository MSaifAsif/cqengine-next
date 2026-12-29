/**
 * Copyright 2026 Jiahui Zhang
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
package com.googlecode.cqengine.query.parser.common;

import com.googlecode.cqengine.query.Query;
import com.googlecode.cqengine.query.parser.cqn.CQNParser;
import com.googlecode.cqengine.query.parser.sql.SQLParser;
import com.googlecode.cqengine.testutil.Car;
import org.antlr.v4.runtime.RuntimeMetaData;
import org.junit.Test;

import static com.googlecode.cqengine.query.QueryFactory.equal;
import static org.junit.Assert.assertEquals;

public class AntlrVersionCompatibilityTest {

    @Test
    public void runtimeIsTheExpectedVersion() {
        assertEquals("4.13.2", RuntimeMetaData.VERSION);
    }

    @Test
    public void sqlParserLoadsGeneratedParserOnCurrentRuntime() {
        SQLParser<Car> parser = new SQLParser<Car>(Car.class);
        parser.registerAttribute(Car.MODEL);
        parser.registerAttribute(Car.PRICE);

        assertQueryEquals(
                equal(Car.MODEL, "Ford"),
                parser.query("SELECT * FROM cars WHERE 'model' = 'Ford'")
        );
    }

    @Test
    public void cqnParserLoadsGeneratedParserOnCurrentRuntime() {
        CQNParser<Car> parser = new CQNParser<Car>(Car.class);
        parser.registerAttribute(Car.MODEL);
        parser.registerAttribute(Car.PRICE);

        assertQueryEquals(
                equal(Car.MODEL, "Ford"),
                parser.query("equal(\"model\", \"Ford\")")
        );
    }

    private static void assertQueryEquals(Query<Car> expected, Query<Car> actual) {
        assertEquals(expected, actual);
        assertEquals(expected.toString(), actual.toString());
    }
}
