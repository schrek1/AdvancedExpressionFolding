package data;

import org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@SuppressWarnings("ALL")
public class NullOrBlankTestData {

    public void blankChecks(String text, Customer customer) {
        boolean qualified = text.isNullOrBlank();
        boolean staticImport = text.isNullOrBlank();
        boolean hasContent = text.isNotBlank();
        boolean negated = text.isNotBlank();
        boolean springText = text.isNotBlank();
        boolean springLength = text.isNotEmpty();
        boolean fromGetter = customer.city.isNullOrBlank();
    }

    public void validate(Customer customer) {
        if (customer?.city.isNullOrBlank()
                || customer.address.isNullOrBlank()
                || customer.zip.isNullOrBlank()) {
            throw new IllegalArgumentException("incomplete customer");
        }
    }

    public void ownerNullCheck(Customer customer, Request request, Info info, Requirement required) {
        boolean blankName = customer?.name.isNullOrBlank();
        boolean emptyName = customer?.name.isNullOrEmpty();
        boolean emptyNameCall = customer?.name.isNullOrEmpty();
        boolean emptyNameField = customer?.name.isNullOrEmpty();
        boolean hasName = !customer?.name.isNullOrBlank();
        boolean hasNameNegated = !customer?.name.isNullOrBlank();
        boolean hasNameField = !customer?.name.isNullOrBlank();
        if (required.email
                && request.email.isNullOrBlank()
                && info?.email.isNullOrBlank()) {
            throw new IllegalStateException("email missing");
        }
    }

    public void notFolded(Customer customer, Customer other, Request request, MyStringUtils utils) {
        boolean differentOwner = customer == null || other.name.isNullOrBlank();
        boolean twoHops = customer == null || customer.address.trim().isNullOrBlank();
        boolean wrongPairing = customer != null && customer.name.isNullOrBlank();
        boolean wrongPairingNotBlank = customer == null || customer.name.isNotBlank();
        boolean ownClass = utils.isBlank(request.email);
        boolean concatenated = isBlank(request.email + "x");
    }

    static class Customer {
        String name;
        String city;
        String address;
        String zip;

        String getName() {
            return name;
        }

        String getCity() {
            return city;
        }

        String getAddress() {
            return address;
        }

        String getZip() {
            return zip;
        }
    }

    static class Request {
        String getEmail() {
            return null;
        }
    }

    static class Info {
        String getEmail() {
            return null;
        }
    }

    static class Requirement {
        boolean isEmail() {
            return true;
        }
    }

    static class MyStringUtils {
        boolean isBlank(String value) {
            return value == null;
        }
    }
}
