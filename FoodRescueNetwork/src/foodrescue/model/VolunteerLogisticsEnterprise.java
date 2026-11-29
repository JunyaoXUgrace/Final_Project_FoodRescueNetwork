package foodrescue.model;

import foodrescue.model.domain.DriverProfile;
import foodrescue.model.organization.DeliveryOrganization;
import foodrescue.model.organization.DispatchOrganization;
import java.util.List;
import java.util.Objects;

// Primary Owner: Neelaveni Ambati. Coordinate pickup readiness with Eda and delivery receipt with Junyao.
public final class VolunteerLogisticsEnterprise extends Enterprise {
    private static final long serialVersionUID = 1L;

    private final RecordDirectory<DriverProfile> drivers = new RecordDirectory<>();

    public VolunteerLogisticsEnterprise(Network network, String name) {
        super(network, name, EnterpriseType.VOLUNTEER_LOGISTICS);
        addOrganization(new DispatchOrganization(this));
        addOrganization(new DeliveryOrganization(this));
    }

    public List<DriverProfile> getDrivers() { return drivers.all(); }

    public void addDriver(DriverProfile profile) {
        Objects.requireNonNull(profile, "Driver profile is required.");
        if (profile.getAccount().getEnterprise() != this
                || getDrivers().stream().anyMatch(driver -> driver.getAccount() == profile.getAccount())) {
            throw new IllegalArgumentException("Choose a driver account in this enterprise without an existing profile.");
        }
        drivers.add(profile.getId(), profile);
    }
}
