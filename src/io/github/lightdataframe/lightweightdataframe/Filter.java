package io.github.lightdataframe.lightweightdataframe;


import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;


/**
 * Provides factory methods for common {@link RowFilter}
 */
public class Filter
{

    /**
     * Strategy that retains only rows with column value matching the predicate
     * @param column column to test
     * @param valueTest predicate to test the column value with
     * @return a row filter that retains only the rows passing the test
     */
    public static RowFilter valueTest(String column, Predicate<Double> valueTest)
    {
        if(column == null)
            throw new IllegalArgumentException("column is null");
        if(valueTest == null)
            throw new IllegalArgumentException("valueTest is null");

        return (df, i) -> {
            if(!df.getColumns().contains(column))
                throw new IllegalArgumentException("column " + column + " not in the dataframe");
            Map<String, Double> row = df.getRow(i);
            return valueTest.test(row.get(column));
        };
    }

    /**
     * Strategy to retain only rows matching the provided values
     * @param values values to test each row with
     * @return a row filter that retains only the rows with the given values
     */
    public static RowFilter valuesMatch(Map<String, Double> values)
    {
        if(values == null)
            throw new IllegalArgumentException("values is null");

        return (df, i) -> {
            if(!df.getColumns().containsAll(values.keySet()))
                throw new IllegalArgumentException("one or more columns not found: [" + String.join(", ", values.keySet()) + "] in [" + String.join(", ", df.getColumns()) + "]");

            Map<String, Double> row = df.getRow(i);
            return values.keySet()
                    .stream()
                    .allMatch(col -> {
                        Double v = values.get(col);
                        if(v == null)
                            v = Double.NaN;
                        return Objects.equals(row.get(col), v);
                    });
        };
    }


    /**
     * Strategy to retain rows based on a given predicate
     * @param rowFilter predicate to test rows with
     * @return a row filter that retains rows based on the given predicate
     */
    public static RowFilter rowTest(Predicate<Row> rowFilter)
    {
        if(rowFilter == null)
            throw new IllegalArgumentException("rowFilter is null");

        return (df, i) -> {
            Row row = df.getRow(i);
            return rowFilter.test(row);
        };
    }


    /**
     * Strategy that retains rows based on their indices
     *
     * @param indexTest predicate to test indices with
     * @return a row filter that retains rows based on their indices
     */
    public static RowFilter indexTest(Predicate<Integer> indexTest)
    {
        if (indexTest == null)
            throw new IllegalArgumentException("indexTest is null");

        return (df, n) -> indexTest.test(n);
    }


    /**
     * Strategy to retain only rows with at least one nan value in the specified columns.
     * If no columns are specified, all columns are checked.
     *
     * @param columns columns to check for nan values, or empty array to check all columns
     * @return a row filter that retains only rows with at least one nan value in the specified columns
     */
    public static RowFilter hasNan(String...columns)
    {
        List<String> columnsList = Arrays.asList(columns);
        return (df, i) ->
        {
            if (!df.getColumns().containsAll(columnsList))
                throw new IllegalArgumentException("one or more columns not found: [" + String.join(", ", Arrays.asList(columns)) + "] in [" + String.join(", ", df.getColumns()) + "]");

            Map<String, Double> row = df.getRow(i);

            if (columns.length > 0)
                for (String col : columns)
                {
                    double value = row.get(col);
                    if (Double.isNaN(value))
                        return true;
                }
            else
                for (double v : row.values())
                    if (Double.isNaN(v))
                        return true;
            return false;
        };
    }

    /**
     * Strategy to retain only the first {@code n} rows (head) of the dataframe
     *
     * @param n number of rows to retain
     * @return a row filter that retains only the first n rows
     */
    public static RowFilter head(int n)
    {
        return (df, i) -> i < n;
    }

    /**
     * Strategy to retain only the last {@code n} rows (tail) of the dataframe
     *
     * @param n number of rows to retain
     * @return a row filter that retains only the last n rows
     */
    public static RowFilter tail(int n)
    {
        return (df, i) -> i >= df.size() - n;
    }

    /**
     * Strategy to retain only the rows withing a specified range
     *
     * @param start start index of the range (inclusive)
     * @param end   end index of the range (exclusive)
     * @return a row filter that retains only the rows in the specified range
     */
    public static RowFilter between(int start, int end)
    {
        return (df, i) -> i >= start && i < end;
    }

    /**
     * Strategy to retain rows randomly by a given probability
     * @param retainProbability probability of retaining a row
     * @return a row filter that retains rows with a given probability
     */
    public static RowFilter random(double retainProbability)
    {
        if(retainProbability < 0 || retainProbability > 1)
            throw new IllegalArgumentException("retainProbability must be between 0 and 1");

        return (df, i) -> Math.random() < retainProbability;
    }

    /**
     * Returns a row filter that reverses the result of another filter
     *
     * @param filter filter to reverse
     * @return a row filter that reverses the result of another filter
     */
    public static RowFilter reversed(RowFilter filter)
    {
        if (filter == null)
            throw new IllegalArgumentException("filter is null");
        return (df, i) -> !filter.testRow(df, i);
    }

    /**
     * Strategy to retain only the first occurrence of each row. Stateful, initializes before processing row 0.
     * @return a row filter that retains only the first occurrence of each row
     */
    public static RowFilter unique()
    {
        List<Row> rows = new ArrayList<>();
        return (df, i) -> {
            if(i == 0)
                rows.clear();

            Row row = df.getRow(i);
            if(rows.contains(row))
                return false;
            rows.add(row);
            return true;
        };
    }

    /**
     * Strategy to retain only duplicate rows. Stateful, initializes before processing row 0.
     * @param onlyFirst whether to retain only the first occurrence of duplicate rows or all occurrences
     * @return a row filter that retains duplicate rows
     */
    public static RowFilter duplicates(boolean onlyFirst)
    {
        List<Row> scanned = new ArrayList<>();
        List<Row> returned = new ArrayList<>();

        return (df, i) -> {
            if(i == 0)
            {
                scanned.clear();
                returned.clear();
            }

            Row row = df.getRow(i);

            if(scanned.contains(row) && !(onlyFirst && returned.contains(row)))
            {
                returned.add(row);
                return true;
            }

            scanned.add(row);
            return false;
        };
    }
}
