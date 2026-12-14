package lt.viko.vetclinic.event;

import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;

/** Published when a visit moves to a different status (e.g. Scheduled -> Completed). */
public record VisitStatusChangedEvent(Visit visit, VisitStatus oldStatus, VisitStatus newStatus) {
}
