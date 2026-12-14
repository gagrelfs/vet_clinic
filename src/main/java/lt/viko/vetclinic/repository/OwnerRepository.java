package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Owner;

import java.util.List;

public interface OwnerRepository extends Repository<Owner> {
    /** Case-insensitive search by name, phone or e-mail. Blank text returns everything. */
    List<Owner> search(String text);
}
