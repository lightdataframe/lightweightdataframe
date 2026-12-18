package io.github.lightdataframe.lightweightdataframe.tests;

import io.github.lightdataframe.lightweightdataframe.Plotter;
import io.github.lightdataframe.lightweightdataframe.Series;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SeriesTest
{


    @Test
    void sample()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, Double.NaN, 9d, 10d));

        Series sample = series.sample(5, false);
        assertEquals(5, sample.size());

        sample = series.sample(20, true);
        assertEquals(20, sample.size());

        sample = series.sample(20, false);
        assertEquals(10, sample.size());

        series = new Series();
        sample = series.sample(20, false);
        assertEquals(0, sample.size());
    }

    @Test
    void sample1()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, Double.NaN, 9d, 10d));

        Series sample = series.sample(20, true, (s, i) -> i);
        assertEquals(20, sample.size());
        sample = series.sample(20, false, (s, i) -> i);
        assertEquals(9, sample.size());

        sample = series.sample(20, false, (s, i) -> i != 0 ? 0 : 1);
        assertEquals(1, sample.size());

        sample = series.sample(20, false, (s, i) -> 0);
        assertEquals(0, sample.size());
    }

    @Test
    void sample2()
    {
        Series s = TestUtil.randomSeries(5, 0.5);
        Series sample = s.sample(20, false);
        assertEquals(5, sample.size());
        for(double v : sample)
            assertTrue(s.contains(v));

        sample = s.sample(20, true);
        assertEquals(20, sample.size());
        for(double v : sample)
            assertTrue(s.contains(v));

    }

    @Test
    void testSampleAllZerosOrNanWeights()
    {
        Series series = TestUtil.randomSeries(5, 0.5);
        Series sample = series.sample(5, true, (s, i) -> 0);
        assertEquals(0, sample.size());
        sample = series.sample(5, true, (s, i) -> Double.NaN);
        assertEquals(0, sample.size());
        sample = series.sample(5, true, (s, i) -> i > 0 ? Double.NaN : 1);
        assertEquals(5, sample.size());
        sample = series.sample(5, false, (s, i) -> i > 0 ? Double.NaN : 1);
        assertEquals(1, sample.size());
    }

    @Test
    void testSampleVisualize()
    {
        Series series = TestUtil.randomSeries(5, 0.1);
        series.set(0, Double.NaN);
        series.print();
        Series sample = series.sample(10, true, (s, i) -> i < 1 ? 100 : 1);
        sample.print();
    }

    @Test
    void testSampleEmptySeries()
    {
        Series series = new Series();
        Series sample = series.sample(20, false, (s, i) -> i);
        assertEquals(0, sample.size());
        sample = series.sample(20, true, (s, i) -> i);
        assertEquals(0, sample.size());
        sample = series.sample(20, true);
        assertEquals(0, sample.size());
        sample = series.sample(20, false);
        assertEquals(0, sample.size());
    }

    @Test
    void unique()
    {
        Series series = new Series(Arrays.asList(1d, Double.NaN, 4d, 4d, 4d, 7d, 7d, 8d, Double.NaN, 10d));
        series.unique().print();
        assertEquals(6, series.unique().size());
    }

    @Test
    void duplicates()
    {
        Series series = new Series(Arrays.asList(1d, Double.NaN, 4d, 4d, 4d, 7d, 7d, 8d, Double.NaN, 10d));

        Series duplicates = series.duplicates(false);
        assertEquals(Arrays.asList(4d, 4d, 7d, Double.NaN), duplicates);
        duplicates = series.duplicates(true);
        assertEquals(Arrays.asList(4d, 7d, Double.NaN), duplicates);

        series = new Series(Arrays.asList(1d, 1d, 1d, 4d, 4d, 4d, 7d, 7d, 8d, Double.NaN, 8d, 8d, Double.NaN, 10d));
        duplicates = series.duplicates(false);
        assertEquals(Arrays.asList(1d, 1d, 4d, 4d, 7d, 8d, 8d, Double.NaN), duplicates);


        duplicates = series.duplicates(true);
        assertEquals(Arrays.asList(1d, 4d, 7d, 8d, Double.NaN), duplicates);
    }

    @Test
    void toDoubleArray()
    {
        Series series = new Series(Arrays.asList(1d, 2d, Double.NaN, Double.NaN, 0d));
        double[] expected = new double[]{1d, 2d, Double.NaN, Double.NaN, 0d};
        assertArrayEquals(expected, series.toDoubleArray());

        series = new Series();
        assertArrayEquals(new double[]{}, series.toDoubleArray());
    }

    @Test
    void argmax()
    {
        int amin = new Series().argmax();
        assertEquals(-1, amin);

        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 0d, 7d, 8d, Double.NaN, Double.NaN));
        assertEquals(7, series.argmax());

        // All nan values
        series = Series.fill(10, Double.NaN);
        assertEquals(-1, series.argmax());
        for(int i = 0; i < 20; i++)
        {
            Series s = TestUtil.randomSeries(10000);
            assertEquals(s.withoutNan().max(), s.get(s.argmax()));
        }

        series = Series.range(0, 1, 0.05);
        assertEquals(19, series.argmax());
    }

    @Test
    void argmin()
    {
        int amin = new Series().argmin();
        assertEquals(-1, amin);


        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 0d, 7d, 8d, Double.NaN, Double.NaN));
        assertEquals(5, series.argmin());

        // All nan values
        series = Series.fill(10, Double.NaN);
        assertEquals(-1, series.argmin());

        for(int i = 0; i < 20; i++)
        {
            Series s = TestUtil.randomSeries(10000);
            assertEquals(s.withoutNan().min(), s.get(s.argmin()));
        }

        series = Series.range(0, 1, 0.05);
        assertEquals(0, series.argmin());
    }

    @Test
    void groupBy()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d));
        Map<Double, Series> groups = series.group(v -> v % 2 == 0 ? 1d : 0d);
        assertEquals(2, groups.size());
        assertEquals(5, groups.get(1d).size());
        assertEquals(5, groups.get(0d).size());


        groups = series.group(v -> v > 0 ? 1d : 0d);
        assertEquals(1, groups.size());
        assertEquals(10, groups.get(1d).size());

        series = new Series(Arrays.asList(-1d, -2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d));
        groups = series.group(v -> v > 0 ? 1d : 0d);
        assertEquals(2, groups.size());
        assertEquals(2, groups.get(0d).size());
        assertEquals(8, groups.get(1d).size());

        series = new Series(Arrays.asList(1d, 2d, Double.NaN, Double.NaN, 5d, 6d, 7d, 8d, 9d, 10d));

        groups = series.group(v -> v);
        assertEquals(9, groups.size());
    }

    @Test
    void map()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d));
        Series mapped = series.map(v -> v * 2);
        assertEquals(series.size(), mapped.size());
        assertEquals(2, mapped.min());
        assertEquals(20, mapped.max());
    }

    @Test
    void map2()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d));
        Series mapped = series.map((s, i) -> Math.pow(s.get(i), 2));
        mapped.print();
    }

    @Test
    void count()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 2d, null, 5d, 6d, 7d, 8d, null, 10d));

        assertEquals(1, series.count(1d));
        assertEquals(2, series.count(2d));
        assertEquals(1, series.count(8d));
        assertEquals(2, series.count(Double.NaN));
    }

    @Test
    void count2()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 2d, null, 5d, 6d, 7d, 8d, null, 10d));

        Map<Double, Integer> counts = series.count();
        assertEquals(1, counts.get(1d));
        assertEquals(2, counts.get(2d));
        assertEquals(1, counts.get(8d));
        assertEquals(2, counts.get(Double.NaN));

        series = TestUtil.randomSeries(2000);
        counts = series.count();
    }


    @Test
    void print()
    {
        new Series().print();
        Series series = Series.range(0, 10, 0.1);
        series.print();

        Series.setMaxPrintedValues(0);
        series.print();
        Series.setPrintedValuesLength(7);
        Series.setMaxPrintedValues(10);
        Series.setPrintedValuesPrecision(0);
        series.print();
        Series.setMaxPrintedValues(10);
        Series.setPrintedValuesPrecision(5);
        series.print();
        assertThrows(IllegalArgumentException.class, () -> Series.setPrintedValuesLength(-1));
        assertThrows(IllegalArgumentException.class, () -> Series.setPrintedValuesLength(0));
        assertThrows(IllegalArgumentException.class, () -> Series.setMaxPrintedValues(-1));
        assertThrows(IllegalArgumentException.class, () -> Series.setPrintedValuesPrecision(-1));
    }

    @Test
    void zscore()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d));

        double mean = series.average();
        double std = series.std();
        Series zscore = series.zscore();
        assertEquals(series, zscore.map(v -> new BigDecimal(v * std + mean).setScale(8, RoundingMode.DOWN).doubleValue()));
    }

    @Test
    void normalized()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, Double.NaN, 7d, 8d, 9d, 10d));

        Series normalized = series.normalized();
        assertTrue(normalized.all(v -> Double.isNaN(v)));
        assertEquals(Double.NaN, normalized.min());
        assertEquals(Double.NaN, normalized.max());
        assertEquals(0d, series.withoutNan().normalized().min());
        assertEquals(1d, series.withoutNan().normalized().max());

        series = new Series(Arrays.asList(Double.NaN, Double.NaN, Double.NaN));
        normalized = series.normalized();
        assertTrue(normalized.all(v -> Double.isNaN(v)));
    }

    @Test
    void cumsum()
    {
        Series series = new Series(Arrays.asList(1d, 2d, Double.NaN, 4d));
        Series cumsum = series.cumsum();
        assertEquals(1, cumsum.get(0));
        assertEquals(3, cumsum.get(1));
        assertEquals(Double.NaN, cumsum.get(2));
        assertEquals(Double.NaN, cumsum.get(3));

        cumsum = new Series().cumsum();
        assertEquals(0, cumsum.size());

        series = Series.from(0, 1, 2, 4);
        assertEquals(Arrays.asList(0d, 1d, 3d, 7d), series.cumsum());
    }

    @Test
    void sum()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        double sum = series.sum();
        assertEquals(10, sum);
        sum = new Series().sum();
        assertEquals(0, sum);

        Series series0 = new Series(Arrays.asList(1d, 2d, 3d, Double.NaN));
        assertEquals(Double.NaN, series0.sum());
    }

    @Test
    void min()
    {
        Series series = new Series(Arrays.asList(1d, -2d, 3d, 4d));
        assertEquals(-2, series.min());

        assertEquals(Double.NaN, new Series().min());

        series = new Series(Arrays.asList(1d, -2d, 3d, Double.NaN));
        assertEquals(Double.NaN, series.min());
    }

    @Test
    void max()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4.5));
        assertEquals(4.5, series.max());

        assertEquals(Double.NaN, new Series().max());

        series = new Series(Arrays.asList(1d, 2d, 3d, Double.NaN));
        assertEquals(Double.NaN, series.max());
    }

    @Test
    void average()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        double mean = (1 + 2 + 3 + 4) / 4d;
        assertEquals(mean, series.average());

        assertEquals(Double.NaN, new Series().average());

        series = new Series(Arrays.asList(1d, 2d, Double.NaN, 4d));
        assertEquals(Double.NaN, series.average());
    }

    @Test
    void varAndStd()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        double mean = (1 + 2 + 3 + 4) / 4d;
        double var = ((4 - mean) * (4 - mean) + (3 - mean) * (3 - mean) + (2 - mean) * (2 - mean) + (1 - mean) * (1 - mean)) / 4d;
        double std = Math.sqrt(var);

        assertTrue(series.var() > 0);
        assertEquals(var, series.var());
        assertEquals(std, series.std());

        assertEquals(
                BigDecimal.valueOf(series.var()).setScale(8, RoundingMode.DOWN),
                BigDecimal.valueOf(Math.pow(series.std(), 2)).setScale(8, RoundingMode.DOWN)
        );

        assertEquals(Double.NaN, new Series().var());
        assertEquals(Double.NaN, new Series().std());

        series = new Series(Arrays.asList(1d, 2d, Double.NaN, 4d));
        assertEquals(Double.NaN, series.var());
        assertEquals(Double.NaN, series.std());
    }

    @Test
    void headAndTail()
    {
        Series series = Series.from(0, 1, 2, 4);
        Series head = series.head(2);
        assertEquals(2, head.size());
        assertEquals(0, head.get(0));
        assertEquals(1, head.get(1));

        head = series.head(5);
        assertEquals(4, head.size());

        head = series.head(0);
        assertEquals(0, head.size());


        Series tail = series.tail(2);
        assertEquals(2, tail.size());
        assertEquals(2, tail.get(0));
        assertEquals(4, tail.get(1));

        tail = series.tail(5);
        assertEquals(4, tail.size());
        tail = series.tail(0);
        assertEquals(0, tail.size());
    }

    @Test
    void headAndTail2()
    {
        Series series = Series.from(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        assertEquals(Arrays.asList(0d, 1d), series.head(2));
        assertEquals(Arrays.asList(8d, 9d, 10d), series.tail(3));

        assertEquals(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d), series.head(20));
        assertEquals(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d), series.tail(20));
    }

    @Test
    void std()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        assertTrue(series.std() > 0);
        assertEquals(Double.NaN, new Series().std());
    }

    @Test
    void middle()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        assertEquals(3, series.middle());
        series = new Series(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d));
        assertEquals(4, series.middle());

        assertEquals(Double.NaN, new Series().middle());
    }

    @Test
    void first()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        assertEquals(1, series.first());

        assertEquals(Double.NaN, new Series().first());
    }

    @Test
    void last()
    {
        Series series = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        assertEquals(4, series.last());

        assertEquals(Double.NaN, new Series().last());
        series = new Series(Arrays.asList(1d, 2d, 3d, 4d, Double.NaN));
        assertEquals(Double.NaN, series.last());
    }

    @Test
    void between()
    {
        Series series = new Series(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d));
        assertEquals(Arrays.asList(1d, 2d), series.between(1, 3));
        assertEquals(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d), series.between(0, 10));
        assertThrows(IllegalArgumentException.class, () -> series.between(-1, 10));
        assertThrows(IllegalArgumentException.class, () -> series.between(0, 11));
    }

    @Test
    void median()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        assertEquals(2.5, series.median());
        series = new Series(Arrays.asList(3d, 2d, 1d, 4d, 10d, 15d));
        assertEquals(3.5, series.median());
        series = new Series(Arrays.asList(1d, 7d, 3d, 4d, 5d, 6d, 2d));
        assertEquals(4, series.median());
        series = new Series(Arrays.asList(1d, 7d, Double.NaN, 4d, Double.NaN, 6d, 2d));
        series.median();
    }

    @Test
    void any()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        assertTrue(series.any(v -> v > 3));
        assertFalse(series.any(v -> v < 0));

        series = new Series(Arrays.asList(3d, Double.NaN, 1d, 4d));

        assertTrue(series.any(v -> Double.isNaN(v)));
        assertTrue(series.any(v -> v > 3));
    }

    @Test
    void all()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        assertTrue(series.all(v -> v > 0));
        assertFalse(series.all(v -> v < 0));

        series = new Series(Arrays.asList(Double.NaN, Double.NaN));
        assertTrue(series.all(v -> Double.isNaN(v)));
    }

    @Test
    void sorted()
    {
        Series series0 = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        Series series1 = new Series(Arrays.asList(1d, 2d, 3d, 4d));
        assertEquals(series1, series0.sort(v -> v));
        assertEquals(series1, series0.sort(v -> v * 2));

        series1.sort(Comparator.<Double>naturalOrder().reversed());

        assertEquals(series1, series0.sort(v -> -v));
    }

    @Test
    void test()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        Series test = series.test(v -> v > 2);
        assertEquals(1, test.get(0));
        assertEquals(0, test.get(1));
        assertEquals(0, test.get(2));
        assertEquals(1, test.get(3));
        series = new Series(Arrays.asList(3d, 2d, Double.NaN, 4d));
        test = series.test(v -> v > 2);
        assertEquals(1, test.get(0));
        assertEquals(0, test.get(1));
        assertEquals(0, test.get(2));
        assertEquals(1, test.get(3));
    }

    @Test
    void hasNan()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        assertFalse(series.hasNan());
        series = new Series(Arrays.asList(3d, 2d, 1d, 4d, Double.NaN));
        assertTrue(series.hasNan());
        series = new Series(Arrays.asList(Double.NaN, Double.NaN));
        assertTrue(series.hasNan());
    }

    @Test
    void statistics()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, Double.NaN));

        series.statistics();

        Series series2 = new Series();
        series2.statistics();
    }

    @Test
    void percentile()
    {
        Series series = Series.fill(1303, 1).map(v -> Math.random() * 100);

        assertEquals(series.max(), series.percentileValue(1));
        assertEquals(series.min(), series.percentileValue(0));
        assertEquals(1d / series.size(), series.percentile(series.min()));
        assertEquals(1, series.percentile(series.max()));

        for(double v : series)
        {
            double percentile = series.percentile(v);
            double valueBack = series.percentileValue(percentile);
            assertEquals(v, valueBack);
        }
    }


    @Test
    void percentile2()
    {
        Series series = Series.range(-10, 10, 1);
        double percentile = series.percentile(2);
        double value = series.percentileValue(percentile);
        assertEquals(percentile, series.percentile(value));

        percentile = series.percentile(-10);
        value = series.percentileValue(percentile);
        assertEquals(percentile, series.percentile(value));
        assertThrows(IllegalArgumentException.class, () -> series.percentileValue(-1));
        assertThrows(IllegalArgumentException.class, () -> series.percentileValue(2));

    }

    @Test
    void slidingWindow()
    {
        Series s = Series.from(1,2,3,4,5,6,7,8,9,10);
        List<Series> windows = s.slidingWindow(6, 5);

        assertEquals(2, windows.size());
        assertEquals(Arrays.asList(1d,2d,3d,4d,5d), windows.get(0));
        assertEquals(Arrays.asList(7d,8d,9d,10d), windows.get(1));

    }

    @Test
    void testEquals()
    {
        Series series0 = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        Series series1 = new Series(Arrays.asList(3d, 2d, 1d, 4d));
        assertEquals(series0, series1);
        assertNotEquals(series0, series1.sort(v -> v));
        series0 = new Series(Arrays.asList(3d, Double.NaN, 1d, 4d));
        series1 = new Series(Arrays.asList(3d, Double.NaN, 1d, 4d));
        assertEquals(series0, series1);
    }

    @Test
    void collector()
    {
        List<Object> objs = Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d);

        Series series = objs.stream().collect(Series.collector(o -> (Double)o));
        assertEquals(objs.size(), series.size());
        assertEquals(Arrays.asList(1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d), series);
    }

    @Test
    public void range()
    {
        Series range = Series.range(0, 0.1, 0.001);
        assertEquals(100, range.size());
        assertEquals(5, Series.range(0, 5, 1).size());

        range = Series.range(0, 100, 1);
        assertEquals(100, range.size());
        assertThrows(IllegalArgumentException.class, () -> Series.range(0, Double.NaN, 0));
    }

    @Test
    public void from()
    {
        Series s = Series.range(0, 1, 0.1);
        s = Series.range(0, 1, 0.033333333333333333333333);
        s.print();
        assertEquals(5, Series.from(0, 1, 2, 3, 4).size());
        assertEquals(5, Series.from(0, 1, 2, Double.NaN, 4).size());
    }

    @Test
    public void replace()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, Double.NaN, Double.NaN));
        series = series.replace(0.0, v -> Double.isNaN(v));
        assertFalse(series.hasNan());
        series = series.replace(5d, v -> v == 2d);
        assertEquals(5, series.get(1));

        series = new Series(Arrays.asList(3d, 2d, 1d, Double.NaN, Double.NaN));
        series = series.replace(Double.NaN, v -> !Double.isNaN(v));
        assertTrue(series.all(v -> Double.isNaN(v)));
    }

    @Test
    void bins()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, Double.NaN, Double.NaN));
        Map<Double, Series> bins = series.bins(4, 0, 4);
        assertEquals(5, bins.size());

        series = new Series(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d));
        bins = series.bins(10, 0, 10);
        assertEquals(11, bins.size());

        series = new Series(Arrays.asList(0d, 1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d));

        bins = series.bins(10, 5, 5);

    }
    @Test
    void binsInvalid()
    {
        Series series = new Series(Arrays.asList(3d, 2d, 1d, Double.NaN, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> series.bins(0, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> series.bins(-1, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> series.bins(0, 3, 2));
    }

    @Test
    void bins2()
    {
        Series series = TestUtil.randomSeries(20);
        Map<Double, Series> bins = series.bins(5, series.withoutNan().min(), series.withoutNan().max());
        assertEquals(6, bins.size());
    }

    @Test
    void binsGraph() throws InterruptedException
    {
        Series s = TestUtil.randomGaussianSeries(1000, 10, 2, 0.05);

        Map<Double, Series> bins = s.bins(20, 0, 20);
        assertEquals(21, bins.size());

        bins.remove(Double.NaN);
        assertEquals(20, bins.size());

        Series binSeries = new Series();
        for(Series s0 : bins.values())
            binSeries.add((double)s0.size());

        Plotter.line(binSeries);
    }
}