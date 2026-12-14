package lt.viko.vetclinic.model;

import lt.viko.vetclinic.util.Validator;

public class Owner {
    private int id;
    private String fullName;
    private String phone;
    private String email;
    private String address;

    public Owner(int id, String fullName, String phone, String email, String address) {
        this.id = id;
        setFullName(fullName);
        setPhone(phone);
        setEmail(email);
        setAddress(address);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public final void setFullName(String fullName) {
        this.fullName = Validator.requireText(fullName, "Full name", 100);
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) {
        this.phone = Validator.requirePhone(phone);
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        this.email = Validator.requireEmail(email);
    }

    public String getAddress() {
        return address;
    }

    public final void setAddress(String address) {
        this.address = Validator.optionalText(address, "Address", 200);
    }

    @Override
    public String toString() {
        return fullName;
    }
}
