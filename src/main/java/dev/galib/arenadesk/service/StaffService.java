package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.Repositories;
import java.util.List;

/** Admin-only management of staff accounts. */
public class StaffService {
    private final Repositories repos;

    public StaffService(Repositories repos) {
        this.repos = repos;
    }

    public List<StaffUser> all() {
        return repos.users().findAll();
    }

    /** Saves an account. For an existing account, an empty password keeps the old one. */
    public StaffUser save(StaffUser acting, StaffUser u, char[] newPassword) {
        requireAdmin(acting);
        if (u.username() == null || !u.username().matches("[a-zA-Z0-9._]{3,30}")) {
            throw new ServiceException("Username must be 3-30 letters, digits, dots or underscores.");
        }
        if (u.fullName() == null || u.fullName().isBlank()) {
            throw new ServiceException("Full name is required.");
        }
        repos.users().findByUsername(u.username())
                .filter(o -> o.id() != u.id())
                .ifPresent(o -> {
                    throw new ServiceException("Username \"" + u.username() + "\" is taken.");
                });
        boolean hasPassword = newPassword != null && newPassword.length > 0;
        if (u.id() == 0 && !hasPassword) {
            throw new ServiceException("A new account needs a password.");
        }
        if (hasPassword && newPassword.length < 8) {
            throw new ServiceException("Password must have at least 8 characters.");
        }
        if (u.id() == acting.id() && (!u.active() || u.role() != Role.ADMIN)) {
            throw new ServiceException("You cannot disable or demote your own account.");
        }
        String hash = hasPassword ? PasswordHasher.hash(newPassword)
                : repos.users().findById(u.id()).map(StaffUser::passwordHash).orElseThrow();
        return repos.users().save(u.withPasswordHash(hash));
    }

    private static void requireAdmin(StaffUser acting) {
        if (acting == null || !acting.isAdmin()) {
            throw new ServiceException("Only admins can manage staff accounts.");
        }
    }
}
