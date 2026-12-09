package dev.galib.arenadesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class CustomerAndStaffServiceTest {
    private final TestFixtures fx = new TestFixtures();
    private final CustomerService customers = new CustomerService(fx.repos, TestFixtures.CLOCK);
    private final StaffService staff = new StaffService(fx.repos);

    @Test
    void phoneNumbersMustBeUnique() {
        assertThrows(ServiceException.class, () -> customers.save(
                new Customer(0, "Copy Cat", "+15550001", null, MembershipTier.STANDARD, null)));
    }

    @Test
    void invalidEmailIsRejected() {
        assertThrows(ServiceException.class, () -> customers.save(
                new Customer(0, "New Person", "+15559999", "not-an-email", MembershipTier.STANDARD, null)));
    }

    @Test
    void searchMatchesNamePhoneAndEmail() {
        assertEquals(1, customers.search("lopez").size());
        assertEquals(1, customers.search("0002").size());
    }

    @Test
    void customersWithBookingsCannotBeDeleted() {
        fx.bookings().create(new BookingRequest(fx.court.id(), fx.standard.id(), TestFixtures.TODAY.plusDays(1),
                LocalTime.of(10, 0), LocalTime.of(11, 0), false, null, null), fx.desk);
        assertThrows(ServiceException.class, () -> customers.delete(fx.standard.id()));
    }

    @Test
    void onlyAdminsManageStaff() {
        StaffUser newUser = new StaffUser(0, "new.user", null, "New User", "3", Role.STAFF, true);
        assertThrows(ServiceException.class, () -> staff.save(fx.desk, newUser, "Password1".toCharArray()));
        assertEquals("new.user", staff.save(fx.admin, newUser, "Password1".toCharArray()).username());
    }

    @Test
    void adminCannotDemoteThemselves() {
        StaffUser demoted = new StaffUser(fx.admin.id(), "boss", null, "Boss", "1", Role.STAFF, true);
        assertThrows(ServiceException.class, () -> staff.save(fx.admin, demoted, new char[0]));
    }

    @Test
    void shortPasswordsAreRejected() {
        StaffUser u = new StaffUser(0, "shorty", null, "Short", "4", Role.STAFF, true);
        assertThrows(ServiceException.class, () -> staff.save(fx.admin, u, "abc".toCharArray()));
    }
}
