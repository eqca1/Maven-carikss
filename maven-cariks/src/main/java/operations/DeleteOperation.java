package operations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeleteOperation {
	public static int deleteRecord(Connection con, String tableName, 
			String pkColumn, String pkValue) throws SQLException {
			
		if(tableName == "actor") {
			String sqlFilmActor = "DELETE FROM film_actor WHERE actor_id = ?";
			try(PreparedStatement ps = con.prepareStatement(sqlFilmActor)) {
				ps.setString(1, pkValue);
				ps.executeUpdate();
			}
		}
		if(tableName == "category") {
			String sqlFilmCategory = "DELETE FROM film_category WHERE category_id = ?";
			try(PreparedStatement ps = con.prepareStatement(sqlFilmCategory)) {
				ps.setString(1, pkValue);
				ps.executeUpdate();
			}
		}
		String sql = "DELETE FROM " + tableName + " WHERE " 
			+ pkColumn + " = ?";
		try(PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, pkValue);
			return ps.executeUpdate();
		}
	}
}
