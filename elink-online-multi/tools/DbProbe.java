import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;

public class DbProbe {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("usage: DbProbe <sql> [params...]");
            System.exit(2);
        }

        String sql = args[0];
        String[] params = Arrays.copyOfRange(args, 1, args.length);

        String url = System.getProperty("db.url", "jdbc:postgresql://localhost:5433/eai");
        String user = System.getProperty("db.user", "eai");
        String password = System.getProperty("db.password", "eaiadmin");

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setString(i + 1, params[i]);
            }

            boolean hasResultSet = statement.execute();
            if (!hasResultSet) {
                System.out.println("updated=" + statement.getUpdateCount());
                return;
            }

            try (ResultSet rs = statement.getResultSet()) {
                int columnCount = rs.getMetaData().getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    if (i > 1) {
                        System.out.print('\t');
                    }
                    System.out.print(rs.getMetaData().getColumnLabel(i));
                }
                System.out.println();

                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        if (i > 1) {
                            System.out.print('\t');
                        }
                        Object value = rs.getObject(i);
                        System.out.print(value == null ? "" : value);
                    }
                    System.out.println();
                }
            }
        }
    }
}
