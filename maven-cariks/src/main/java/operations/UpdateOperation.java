package operations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class UpdateOperation {
	public static int updateRecord(Connection con, 
	String tableName, List<String> columns, List<String> values)
	throws SQLException{
		
		StringBuilder sql = 
		new StringBuilder("UPDATE ").append(tableName)
		.append(" SET ");
		
		for(int i=1; i < columns.size(); i++) {
			if(i > 1) {
				sql.append(", ");
			}
			sql.append(columns.get(i)).append(" = ?");
		}
		
		sql.append(" WHERE ").append(columns.get(0)).append(" = ?");
		try (PreparedStatement ps = 
				con.prepareStatement(sql.toString())) {
			
			for(int i=1; i<values.size(); i++) {
				String v = values.get(i);
				ps.setString(i, values.get(i));
			}
			
			ps.setString(values.size(), values.get(0));
			return ps.executeUpdate();
		}
	}
}

