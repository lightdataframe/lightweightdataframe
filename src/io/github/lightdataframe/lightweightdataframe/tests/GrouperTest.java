package io.github.lightdataframe.lightweightdataframe.tests;

import io.github.lightdataframe.lightweightdataframe.*;
import org.junit.jupiter.api.Test;

import javax.xml.crypto.Data;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class GrouperTest
{

    @Test
    void testSplitValid()
    {
        RowGrouper rowGrouper = Grouper.split(4);

        Dataframe df = TestUtil.randomDataframe(8);

        Map<Object, Dataframe> groups = df.group(rowGrouper);
        assertEquals(4, groups.size());

        // Test splitting into groups
        List<Object> result = rowGrouper.getRowGroups(df, 4);
        assertEquals(Collections.singletonList(2), result);

        groups = df.group(Grouper.split(1));

        assertEquals(1, groups.size());
    }

    @Test
    void testSplitValid1()
    {
        RowGrouper rowGrouper = Grouper.split(4);

        Dataframe df = TestUtil.randomDataframe(14);
        Map<Object, Dataframe> groups = df.group(rowGrouper);
        assertEquals(4, groups.size());
    }

    @Test
    void testSplitInvalid()
    {
        // Test invalid splits
        assertThrows(IllegalArgumentException.class, () -> Grouper.split(0));
        assertThrows(IllegalArgumentException.class, () -> Grouper.split(-1));
    }

    @Test
    void testGroupByColumnValuesValid()
    {
        Dataframe df = TestUtil.randomDataframe(8);

        RowGrouper rowGrouper = Grouper.groupByColumnValues("col1", "col2");

        for(int n = 0; n < df.size(); n++)
        {
            // Group rows by col1 and col2 values
            List<Object> expected = Arrays.asList(df.getRow(n).get("col1"), df.getRow(n).get("col2"));
            List<Object> result = rowGrouper.getRowGroups(df, n);
            assertEquals(Collections.singletonList(expected), result);
        }
    }

    @Test
    void testGroupByColumnValuesInvalidColumns()
    {
        Dataframe df = TestUtil.randomDataframe(8);

        // Test invalid column names
        RowGrouper rowGrouper = Grouper.groupByColumnValues("col1", "invalid_col");
        assertThrows(IllegalArgumentException.class, () -> rowGrouper.getRowGroups(df, 0));
    }

    @Test
    void testSlidingWindowValid()
    {
        RowGrouper rowGrouper = Grouper.slidingWindow(6, 5);
        Dataframe df = TestUtil.randomDataframe(8);

        Map<Object, Dataframe> groups = df.group(rowGrouper);

        // Test a valid sliding window
        List<Object> result = rowGrouper.getRowGroups(df, 4);
        assertEquals(Collections.singletonList(0), result);
    }

    @Test
    void testSlidingWindowValid2()
    {
        RowGrouper rowGrouper = Grouper.slidingWindow(3, 5);
        Dataframe df = TestUtil.randomDataframe(8);

        Map<Object, Dataframe> groups = df.group(rowGrouper);
    }

    @Test
    void testSlidingWindowEmptyGroup()
    {
        RowGrouper rowGrouper = Grouper.slidingWindow(1, 3);
        Dataframe df = TestUtil.randomDataframe(8);

        // Test with an index not a multiple of step
        List<Object> result = rowGrouper.getRowGroups(df, 3);
        assertFalse(result.isEmpty());
    }

    @Test
    void testSlidingWindowInvalidParams()
    {
        // Test slidingWindow with invalid parameters
        assertThrows(IllegalArgumentException.class, () -> Grouper.slidingWindow(1, -1));
        assertThrows(IllegalArgumentException.class, () -> Grouper.slidingWindow(0, 1));
        assertThrows(IllegalArgumentException.class, () -> Grouper.slidingWindow(1, 0));
    }

    @Test
    void testRandomGroups()
    {
        Dataframe df = TestUtil.randomDataframe(16);
        RowGrouper grouper = Grouper.random(16,1);

        Map<Object, Dataframe> groups = df.group(grouper);


        Dataframe df2 = df.groupAggregate(
                grouper,
                new Aggregator()
                        .addAggregation("test", df0 -> df0.getColumn("col0").sum())
        );

    }

    @Test
    void trainTestSplit()
    {
        Dataframe df = TestUtil.randomDataframe(13);

        Map<Object, Dataframe>  groups = df.group(Grouper.trainTestSplit(0.4));
        assertEquals(2, groups.size());
        Dataframe finalDf = df;

        df = new Dataframe();
        groups = df.group(Grouper.trainTestSplit(0.4));
        assertEquals(2, groups.size());

        df = TestUtil.randomDataframe(1);
        groups = df.group(Grouper.trainTestSplit(0.4));
        assertEquals(2, groups.size());

        assertThrows(IllegalArgumentException.class, () -> finalDf.group(Grouper.trainTestSplit(-1)));
        assertThrows(IllegalArgumentException.class, () -> finalDf.group(Grouper.trainTestSplit(1.1)));
    }

    @Test
    void binsTest()
    {
        Dataframe df = new Dataframe();

        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 0d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 1d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 2d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 3d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 4d);
        df.append(row);

        df.print();
        Map<Object, Dataframe>  groups = df.group(Grouper.bins("col0", 5, 0, 5));

    }

    @Test
    void binsGraph() throws InterruptedException
    {
        Dataframe df = new Dataframe();
        df.setColumn("gaussian", TestUtil.randomGaussianSeries(1000, 20, 5, 0.05));
        df.setColumn("uniform", TestUtil.randomSeries(1000, 0.05));

        RowGrouper grouper = Grouper.bins("gaussian", 20, 0, 40);

        Map<Object, Dataframe> groups = df.group(grouper);
        groups.remove(Double.NaN);

        Dataframe result = df.groupAggregate(grouper,
                new Aggregator()
                        .addAggregation("size", Dataframe::size)
                        .addAggregation("maxu", df0 -> df0.getColumn("uniform").withoutNan().max() * 100)
        );
        assertEquals(21, result.size());

        result = result.remove(result.size() - 1);
        result.print();
        Plotter.line(result);
    }

    @Test
    void binsTest2()
    {
        Dataframe df = TestUtil.randomDataframe(1000);
        Map<Object, Dataframe>  groups = df.group(Grouper.bins("col0", 10, df.getColumn("col0").withoutNan().min(), df.getColumn("col0").withoutNan().max()));
        assertEquals(11, groups.size());
    }

    @Test
    void binsTest3()
    {
        Dataframe df = new Dataframe();

        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", Double.NaN);
        df.append(row);
        Map<Object, Dataframe>  groups = df.group(Grouper.bins("col0", 10, 0, 2));
        assertEquals(11, groups.size());
    }

    @Test
    void binsTest4()
    {
        Dataframe df = new Dataframe();
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 2d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 1d);
        df.append(row);
        row = new LinkedHashMap<>();
        row.put("col0", 4d);
        df.append(row);

        RowGrouper grouper = Grouper.bins("col0", 1, 1, 1);
        Map<Object, Dataframe> groups = df.group(grouper);
        assertEquals(2, groups.size());
        assertEquals(0, groups.values().stream().findFirst().get().size());
    }
}
