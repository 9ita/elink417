import java.sql.*;
public class CheckUsers {
  public static void main(String[] args) throws Exception {
    Class.forName("org.postgresql.Driver");
    try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5433/eai","eai","eaiadmin");
         Statement s = c.createStatement();
         ResultSet rs = s.executeQuery("select userid, password, authorities, status, usertype from eai.tseaiau02 order by userid")) {
      while (rs.next()) {
        System.out.println(rs.getString(1)+"|"+rs.getString(2)+"|"+rs.getString(3)+"|"+rs.getString(4)+"|"+rs.getString(5));
      }
    }
  }
}
