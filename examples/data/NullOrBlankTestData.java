package data;

import org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@SuppressWarnings("ALL")
public class NullOrBlankTestData {

    public void blankChecks(String text, Customer customer) {
        boolean qualified = StringUtils.isBlank(text);
        boolean staticImport = isBlank(text);
        boolean hasContent = StringUtils.isNotBlank(text);
        boolean negated = !StringUtils.isBlank(text);
        boolean springText = org.springframework.util.StringUtils.hasText(text);
        boolean springLength = org.springframework.util.StringUtils.hasLength(text);
        boolean fromGetter = StringUtils.isBlank(customer.getCity());
    }

    public void validate(Customer customer) {
        if (customer == null
                || isBlank(customer.getCity())
                || isBlank(customer.getAddress())
                || isBlank(customer.getZip())) {
            throw new IllegalArgumentException("incomplete customer");
        }
    }

    public void ownerNullCheck(Customer customer, Request request, Info info, Requirement required) {
        boolean blankName = customer == null || isBlank(customer.getName());
        boolean emptyName = customer == null || StringUtils.isEmpty(customer.getName());
        boolean emptyNameCall = customer == null || customer.getName().isEmpty();
        boolean emptyNameField = customer == null || customer.name.isEmpty();
        boolean hasName = customer != null && isNotBlank(customer.getName());
        boolean hasNameNegated = customer != null && !isBlank(customer.getName());
        boolean hasNameField = customer != null && StringUtils.isNotBlank(customer.name);
        if (required.isEmail()
                && isBlank(request.getEmail())
                && (info == null || isBlank(info.getEmail()))) {
            throw new IllegalStateException("email missing");
        }
    }

    public void notFolded(Customer customer, Customer other, Request request, MyStringUtils utils) {
        boolean differentOwner = customer == null || isBlank(other.getName());
        boolean twoHops = customer == null || isBlank(customer.getAddress().trim());
        boolean wrongPairing = customer != null && isBlank(customer.getName());
        boolean wrongPairingNotBlank = customer == null || isNotBlank(customer.getName());
        boolean ownClass = utils.isBlank(request.getEmail());
        boolean concatenated = isBlank(request.getEmail() + "x");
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
