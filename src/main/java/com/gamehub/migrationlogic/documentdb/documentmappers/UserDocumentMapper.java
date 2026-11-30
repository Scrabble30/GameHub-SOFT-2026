package com.gamehub.migrationlogic.documentdb.documentmappers;

import com.gamehub.migrationlogic.MySqlSnapshot;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import static com.gamehub.migrationlogic.documentdb.documentmappers.SnapshotValues.*;
import com.gamehub.entity.document.UserDocument;
import com.gamehub.enums.UserRole;
/**
 * Reads user data from the MySQL snapshot.
 * Builds UserDocument objects for the migration.
 * The migration service passes the results to a MongoDB repository.
 */
@Component
public class UserDocumentMapper {
    public List<UserDocument> mapAll(MySqlSnapshot snapshot) {
        return snapshot.tables().get("app_users").stream().map(row -> new UserDocument(
                id(row, "id"), string(row, "email"), string(row, "password_hash"),
                UserRole.valueOf(string(row, "role")), enabled(row.get("is_enabled")), time(row, "created_at"))).toList();
    }
    private boolean enabled(Object value) {
        return value instanceof Boolean flag ? flag : ((Number) value).intValue() != 0;
    }
}
