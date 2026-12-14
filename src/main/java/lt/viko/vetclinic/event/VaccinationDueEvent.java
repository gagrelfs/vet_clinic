package lt.viko.vetclinic.event;

import lt.viko.vetclinic.model.Vaccination;

/** Published for each vaccination that is overdue or due soon. {@code daysLeft} is negative when overdue. */
public record VaccinationDueEvent(Vaccination vaccination, long daysLeft) {
    public boolean isOverdue() {
        return daysLeft < 0;
    }
}
