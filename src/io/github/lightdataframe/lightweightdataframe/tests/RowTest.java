package io.github.lightdataframe.lightweightdataframe.tests;

import io.github.lightdataframe.lightweightdataframe.Dataframe;
import io.github.lightdataframe.lightweightdataframe.Filter;
import io.github.lightdataframe.lightweightdataframe.Row;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class RowTest
{
    Dataframe df;

    @BeforeEach
    void initialize()
    {
        df = TestUtil.randomDataframe(10);
    }

    @Test
    public void testRow()
    {
        Row r0 = df.getRow(0);
        Row r1 = df.getRow(1);

        Map<String, Double> map = new HashMap<>(r0);
        assertEquals(r0, map);

        assertNotEquals(r0, r1);
        assertNotEquals(r1, map);

        assertEquals(0, df.find(Filter.rowTest(row -> row.equals(map))).get(0));

        map.remove("col0");
        assertNotEquals(r0, map);
    }

    @Test
    void hashMapTest()
    {
        Dataframe df = new Dataframe();

        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        map.put("col0", 1d);
        map.put("col1", 2d);
        map.put("col2", 2d);
        map.put("col3", 2d);
        df.append(map);

        HashMap<String, Double> map2 = new HashMap<>(map);
        map2.put("col0", -1d);
        df.append(map2);
        df.insert(0, map2);
        df.print();
    }

    @Test
    void getTest()
    {
        Row r0 = df.getRow(0);
        assertDoesNotThrow(() -> r0.get("col0"));
        assertThrows(IllegalArgumentException.class, () -> r0.get("invalid_column"));
    }

    @Test
    void equalTest()
    {
        Map<String, Double> map = new HashMap<>(df.getRow(0));
        assertEquals(df.getRow(0), map);
        map.put("newcol", 4d);
        assertNotEquals(df.getRow(0), map);
        map.remove("newcol");
        map.remove("col0");
        assertNotEquals(df.getRow(0), map);

        assertEquals(df.getRows(), df.reorderColumns("col3").getRows());
    }
}
