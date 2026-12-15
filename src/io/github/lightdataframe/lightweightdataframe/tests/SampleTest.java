package io.github.lightdataframe.lightweightdataframe.tests;

import io.github.lightdataframe.lightweightdataframe.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.*;



public class SampleTest
{
    Dataframe df;


    private static RowScorer mapByColumn(String column, ToDoubleFunction<Double> mapper)
    {
        return (df, i) -> mapper.applyAsDouble(df.getRow(i).get(column));
    }

    private static RowScorer mapByIndex(ToDoubleFunction<Integer> mapper)
    {
        return (df, i) -> mapper.applyAsDouble(i);
    }

    @BeforeEach
    void initialize()
    {
        df = TestUtil.randomDataframe(1000);
    }

    @Test
    void testWithReplacementAllContained()
    {
        Dataframe sampled = df.sample(5000, true);
        assertEquals(5000, sampled.size());

        for(int i=0;i<sampled.size();i++)
        {
            Row row = sampled.getRow(i);
            assertFalse(df.find(Filter.valuesMatch(row)).isEmpty());
        }
    }

    @Test
    void testWithoutReplacementAllContained()
    {
        Dataframe sampled = df.sample(2000, false);
        assertEquals(df.size(), sampled.size());

        for(int i = 0; i < sampled.size(); i++)
        {
            Row row = sampled.getRow(i);
            assertFalse(df.find(Filter.valuesMatch(row)).isEmpty());
        }
    }

    @Test
    void testWithoutReplacementAllNans()
    {
        Dataframe sampled = df.sample(2000, false, mapByColumn("col3", v -> v));
        assertEquals(0, sampled.size());

        sampled = df.sample(1000, true, (d, j) -> Double.NaN);

        assertEquals(0, sampled.size());
    }

    @Test
    void testSampling()
    {
        assertTrue(df.getColumn("col3").all(v -> Double.isNaN(v)));

        Dataframe df0 = df.filter(Filter.head(10));
        df0.set("col3", 0, 9);
        df0.set("col3", 1, 1);

        Dataframe.setMaxPrintedRows(50);
        Dataframe sampled = df0.sample(1000, true,  mapByColumn("col3", v -> v));
        sampled.print();

        double count9 = sampled.getColumn("col3").count(9d);
        double count1 = sampled.getColumn("col3").count(1d);
        double sum = count9 + count1;

        double perc9 = count9 / sum;
        double perc1 = count1 / sum;
        double tolerance = 0.05;
        assertTrue(Math.abs(0.9 - perc9) < tolerance);
        assertTrue(Math.abs(0.1 - perc1) < tolerance);
    }

    @Test
    void testSamplingInvalid()
    {
        assertThrows(IllegalArgumentException.class, () -> df.sample(-1, true));
        assertThrows(IllegalArgumentException.class, () -> df.sample(-1, false));
        assertThrows(IllegalArgumentException.class, () -> df.sample(10, true, (d, j) -> -1));
        assertThrows(IllegalArgumentException.class, () -> df.sample(10, true, mapByColumn("col0", v -> v)));
    }

    @Test
    void testSampling2()
    {
        Dataframe sampled;
        for(int size : Arrays.asList(10, 20, 30))
        {
            sampled = df.sample(size, true);
            assertEquals(size, sampled.size());
        }

        sampled = df.sample(10000, false);
        assertEquals(df.size(), sampled.size());

        sampled = df.sample(10000, false, (d, j) -> 1d);
        assertEquals(df.size(), sampled.size());
    }

    @Test
    void testSamplingEmptyDataframe()
    {
        Dataframe empty = new Dataframe();

        Dataframe sampled = empty.sample(1000, true, (d, j) -> 1d);
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, false, (d, j) -> 1d);
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, true);
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, false);
        assertEquals(0, sampled.size());
    }

    @Test
    void testZeroWeight()
    {
        df.set("col3", 0, 0);
        df.set("col3", 1, 1);
        df.set("col3", 2, 2);

        Dataframe sampled = df.sample(3000, false, mapByColumn("col3", v -> v));

        assertEquals(2, sampled.size());

        for(int i = 0; i < df.size(); i++)
            df.set("col3", i, 0);
        sampled = df.sample(3000, true, mapByColumn("col3", v -> v));

        assertEquals(0, sampled.size());
    }

    @Test
    void testZeroAndNans()
    {
        df.set("col3", 0, 0);
        df.set("col3", 1, 0);
        df.set("col3", 2, 0);
        df.set("col3", 3, 0);
        Dataframe sampled = df.sample(3000, false, mapByColumn("col3", v -> v));
        assertEquals(0, sampled.size());

        for(int i = 10; i < sampled.size(); i++)
            df.set("col3", i, 0);

    }


    @Test
    void testZeroWeights0()
    {
        for(int i = 0; i < 10; i++)
            df.set("col3", i, 1);
        for(int i = 10; i < df.size(); i++)
            df.set("col3", i, 0);
        Dataframe sampled = df.sample(3000, false, mapByColumn("col3", v -> v));
        assertEquals(10, sampled.size());
    }

    @Test
    void testSampleByIndex()
    {
        Dataframe sampled = df.sample(50, true, mapByIndex(i -> i < 10 ? 1 : 0));
        assertEquals(50, sampled.size());

        sampled = sampled.sample(100, false,  mapByIndex(i -> i < 10 ? 1 : 0));
        assertEquals(10, sampled.size());
    }

    @Test
    void testIndexWeight()
    {
        Dataframe sampled = df.sample(10000, false, mapByIndex(i -> i));
        assertEquals(df.size() - 1, sampled.size());
    }

    @Test
    void testEmptyDataframe()
    {
        Dataframe empty = new Dataframe();
        Dataframe sampled = empty.sample(1000, true, mapByIndex(i -> i));
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, false, mapByIndex(i -> i));
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, true);
        assertEquals(0, sampled.size());
        sampled = empty.sample(1000, false);
        assertEquals(0, sampled.size());
    }

    @Test
    void testAllZeroOrNansWeights()
    {
        df.set("col3", 0);

        Dataframe sampled = df.sample(1000, true, mapByColumn("col3", v -> v));
        assertEquals(0, sampled.size());
        df.set("col3", Double.NaN);
        sampled = df.sample(1000, true, mapByColumn("col3", v -> v));
        assertEquals(0, sampled.size());

        for(int i = 0; i < 100; i++)
            df.set("col3", i, 0);
        sampled = df.sample(1000, true, mapByColumn("col3", v -> v));
        assertEquals(0, sampled.size());
    }

    @Test
    void allZeroOrNansExceptFew()
    {
        df.set("col3", 0);
        for(int i = 0; i < 100; i++)
            df.set("col3", i, 1);
        Dataframe sampled = df.sample(4000, true, mapByColumn("col3", v -> v));
        assertEquals(4000, sampled.size());
        sampled = df.sample(4000, false, mapByColumn("col3", v -> v));
        assertEquals(100, sampled.size());
    }

    @Test
    void visualizeTest()
    {
        df = new Dataframe();
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 0d);
        row.put("col1", 1d);
        row.put("col2", Double.NaN);
        df.append(row);
        Map<String, Double> row1 = new LinkedHashMap<>();
        row1.put("col0", 1d);
        row1.put("col1", 10d);
        row1.put("col2", Double.NaN);
        df.append(row1);
        Map<String, Double> row2 = new LinkedHashMap<>();
        row2.put("col0", 0d);
        row2.put("col1", 10d);
        row2.put("col2", 0d);
        df.append(row2);

        Dataframe.setMaxPrintedRows(50);
        Dataframe sampled = df.sample(10, false, mapByColumn("col2", v -> v));
        sampled.print();
    }
}