package io.github.lightdataframe.lightweightdataframe.tests;

import io.github.lightdataframe.lightweightdataframe.Dataframe;
import io.github.lightdataframe.lightweightdataframe.Filter;
import io.github.lightdataframe.lightweightdataframe.RowFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class FilterTest
{
    Dataframe df;

    @BeforeEach
    void initialize()
    {
        df = TestUtil.randomDataframe(200);
    }

    @Test
    public void testHead()
    {
        Dataframe df0 = df.filter(Filter.head(2));
        assertEquals(2, df0.size());
    }

    @Test
    public void testTail()
    {
        Dataframe df0 = df.filter(Filter.tail(2));
        assertEquals(2, df0.size());
    }

    @Test
    public void testBetween()
    {
        Dataframe df0 = df.filter(Filter.between(1, 2));
        assertEquals(1, df0.size());
    }

    @Test
    public void testRowTest()
    {
        Dataframe df0 = df.filter(Filter.rowTest(row -> Double.isNaN(row.get("col1"))));
        assertTrue(df0.getColumn("col1").all(v -> Double.isNaN(v)));
    }

    @Test
    void valueTest()
    {
        Dataframe df0 = df.filter(Filter.valueTest("col1", v -> v > 0));
        assertTrue(df0.getRows().stream().allMatch(r -> r.get("col1") > 0));
    }

    @Test
    void valuesMatch()
    {
        Map<String, Double> values = new LinkedHashMap<>();
        values.put("col0", null);

        Dataframe df0 = df.filter(Filter.valuesMatch(values));
        assertTrue(df0.getRows().stream().allMatch(r -> Double.isNaN(r.get("col0"))));
    }

    @Test
    void invalidInput()
    {
        assertThrows(IllegalArgumentException.class, () -> Filter.valueTest(null, v -> v > 0));
        assertThrows(IllegalArgumentException.class, () -> Filter.valueTest("col0", null));
        assertThrows(IllegalArgumentException.class, () -> df.filter(Filter.valueTest("invalid_col", v -> v > 0)));
        Map<String, Double> invalidValues = new LinkedHashMap<>();
        invalidValues.put("invalid_col", null);
        assertThrows(IllegalArgumentException.class, () -> df.filter(Filter.valuesMatch(invalidValues)));
    }


    @Test
    void unique()
    {
        df = new Dataframe();
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        row.put("col1", 2d);
        row.put("col2", 2d);
        row.put("col3", 2d);
        row.put("col4", 2d);
        row.put("col5", 2d);
        Map<String, Double> row2 = new LinkedHashMap<>();
        row2.put("col0", 3d);
        row2.put("col1", 2d);
        row2.put("col2", 5d);
        row2.put("col3", 2d);
        row2.put("col4", 2d);
        row2.put("col5", 5d);
        df.append(row);
        df.append(TestUtil.randomRow());
        df.append(TestUtil.randomRow());
        df.append(row);
        df.append(TestUtil.randomRow());
        df.append(row2);
        df.append(row2);
        df.append(row);
        assertEquals(8, df.size());
        df.print();
        System.out.println();
        df = df.filter(Filter.unique());
        df.print();
        assertEquals(5, df.size());
    }


    @Test
    void unique2()
    {
        RowFilter filter = Filter.unique();
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        row.put("col1", 2d);
        row.put("col2", 2d);
        row.put("col3", 2d);
        row.put("col4", 2d);
        row.put("col5", 2d);
        Map<String, Double> row2 = new LinkedHashMap<>();
        row2.put("col0", 3d);
        row2.put("col1", 2d);
        row2.put("col2", 5d);
        row2.put("col3", 2d);
        row2.put("col4", 2d);
        row2.put("col5", 5d);
        df = new Dataframe();
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df = df.filter(filter);
        assertEquals(2, df.size());
        assertEquals(row, df.getRow(0));
        assertEquals(row2, df.getRow(1));
        df.print();

        df = new Dataframe();
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df = df.filter(filter);
        assertEquals(2, df.size());
        assertEquals(row2, df.getRow(0));
        assertEquals(row, df.getRow(1));
    }


    @Test
    void duplicates()
    {
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        row.put("col1", 2d);
        row.put("col2", 2d);
        row.put("col3", 2d);
        row.put("col4", 2d);
        row.put("col5", 2d);
        Map<String, Double> row2 = new LinkedHashMap<>();
        row2.put("col0", 3d);
        row2.put("col1", 2d);
        row2.put("col2", 5d);
        row2.put("col3", 2d);
        row2.put("col4", 2d);
        row2.put("col5", 5d);
        df = new Dataframe();
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(TestUtil.randomRow());
        df.append(TestUtil.randomRow());
        Dataframe df0 = df.filter(Filter.duplicates(false));
        df0.print();
        assertEquals(5, df0.size());
        df0 = df.filter(Filter.duplicates(true));
        df0.print();
        assertEquals(2, df0.size());
    }


    @Test
    void duplicates2()
    {
        RowFilter filter = Filter.duplicates(false);
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        row.put("col1", 2d);
        row.put("col2", 2d);
        row.put("col3", 2d);
        row.put("col4", 2d);
        row.put("col5", 2d);
        Map<String, Double> row2 = new LinkedHashMap<>();
        row2.put("col0", 3d);
        row2.put("col1", 2d);
        row2.put("col2", 5d);
        row2.put("col3", 2d);
        row2.put("col4", 2d);
        row2.put("col5", 5d);
        df = new Dataframe();
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(TestUtil.randomRow());
        df.append(TestUtil.randomRow());
        Dataframe df0 = df.filter(filter);
        df = new Dataframe();
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(row2);
        df.append(row);
        df.append(TestUtil.randomRow());
        df.append(TestUtil.randomRow());
        df0 = df.filter(filter);
    }

    @Test
    void uniqueDuplicates()
    {
        RowFilter unique = Filter.unique();
        RowFilter duplicates = Filter.duplicates(false);
        Random random = new Random();
        Map<String, Double> row = new LinkedHashMap<>();
        row.put("col0", 1d);
        row.put("col1", 2d);
        row.put("col2", 2d);
        row.put("col3", 2d);
        row.put("col4", 2d);
        row.put("col5", 2d);

        for(int i = 0; i < 50; i++)
            df.insert(random.nextInt(df.size()), row);

        Dataframe df0 = df.filter(unique);
        Dataframe df1 = df.drop(duplicates);
        assertEquals(df0.getRows(), df1.getRows());

        df0 = df.drop(unique);
        df1 = df.filter(duplicates);
        assertEquals(df0.getRows(), df1.getRows());

        df0 = df.filter(Filter.duplicates(false));
        assertEquals(49, df0.size());
        df0 = df.filter(Filter.duplicates(true));
        assertEquals(1, df0.size());
    }
}
