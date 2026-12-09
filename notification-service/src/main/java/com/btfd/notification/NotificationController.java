package com.btfd.notification;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications")
public class NotificationController {
    private final JdbcTemplate db;public NotificationController(JdbcTemplate db){this.db=db;}
    @GetMapping @PreAuthorize("hasRole('AUDITOR')") public List<Map<String,Object>> list(){return db.queryForList("SELECT * FROM notifications ORDER BY created_at DESC LIMIT 100");}
}
