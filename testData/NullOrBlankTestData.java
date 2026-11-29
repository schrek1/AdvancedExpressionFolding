package data;

import <fold text='...' expand='false'>org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;</fold>

@SuppressWarnings("ALL")
public class NullOrBlankTestData {

    public void blankChecks(String text, Customer customer) <fold text='{...}' expand='true'>{
        boolean qualified = <fold text='' expand='false'>StringUtils.isBlank(</fold>text<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean staticImport = <fold text='' expand='false'>isBlank(</fold>text<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean hasContent = <fold text='' expand='false'>StringUtils.isNotBlank(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        boolean negated = <fold text='' expand='false'>!StringUtils.isBlank(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        boolean springText = <fold text='' expand='false'>org.springframework.util.StringUtils.hasText(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        boolean springLength = <fold text='' expand='false'>org.springframework.util.StringUtils.hasLength(</fold>text<fold text='.isNotEmpty()' expand='false'>)</fold>;
        boolean fromGetter = <fold text='' expand='false'>StringUtils.isBlank(</fold>customer.<fold text='c' expand='false'>getC</fold>ity<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
    }</fold>

    public void validate(Customer customer) <fold text='{...}' expand='true'>{
        if (<fold text='' expand='false'>customer == null
                || isBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='c' expand='false'>getC</fold>ity<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>
                || <fold text='' expand='false'>isBlank(</fold>customer.<fold text='a' expand='false'>getA</fold>ddress<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>
                || <fold text='' expand='false'>isBlank(</fold>customer.<fold text='z' expand='false'>getZ</fold>ip<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>) <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException("incomplete customer");
        }</fold>
    }</fold>

    public void ownerNullCheck(Customer customer, Request request, Info info, Requirement required) <fold text='{...}' expand='true'>{
        boolean blankName = <fold text='' expand='false'>customer == null || isBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean emptyName = <fold text='' expand='false'>customer == null || StringUtils.isEmpty(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrEmpty()' expand='false'>)</fold>;
        boolean emptyNameCall = <fold text='' expand='false'>customer == null || </fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold>.<fold text='isNullOrEmpty' expand='false'>isEmpty</fold>();
        boolean emptyNameField = <fold text='' expand='false'>customer == null || </fold>customer<fold text='?.' expand='false'>.</fold>name.<fold text='isNullOrEmpty' expand='false'>isEmpty</fold>();
        boolean hasName = <fold text='!' expand='false'>customer != null && isNotBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean hasNameNegated = <fold text='!' expand='false'>customer != null && !isBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean hasNameField = <fold text='!' expand='false'>customer != null && StringUtils.isNotBlank(</fold>customer<fold text='?.' expand='false'>.</fold>name<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        if (required.<fold text='e' expand='false'>isE</fold>mail<fold text='' expand='false'>()</fold>
                && <fold text='' expand='false'>isBlank(</fold>request.<fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>
                && <fold text='' expand='false'>(</fold><fold text='' expand='false'>info == null || isBlank(</fold>info<fold text='?.' expand='false'>.</fold><fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold><fold text='' expand='false'>)</fold>) <fold text='{...}' expand='true'>{
            throw new IllegalStateException("email missing");
        }</fold>
    }</fold>

    public void notFolded(Customer customer, Customer other, Request request, MyStringUtils utils) <fold text='{...}' expand='true'>{
        boolean differentOwner = customer == null || <fold text='' expand='false'>isBlank(</fold>other.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean twoHops = customer == null || <fold text='' expand='false'>isBlank(</fold>customer.<fold text='a' expand='false'>getA</fold>ddress<fold text='' expand='false'>()</fold>.trim()<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean wrongPairing = customer != null && <fold text='' expand='false'>isBlank(</fold>customer.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        boolean wrongPairingNotBlank = customer == null || <fold text='' expand='false'>isNotBlank(</fold>customer.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNotBlank()' expand='false'>)</fold>;
        boolean ownClass = utils.isBlank(request.<fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold>);
        boolean concatenated = isBlank(request.<fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold> + "x");
    }</fold>

    static class Customer <fold text='{...}' expand='true'>{
        String name;
        String city;
        String address;
        String zip;

        String getName()<fold text=' { ' expand='false'> {
            </fold>return name;<fold text=' }' expand='false'>
        }</fold>

        String getCity()<fold text=' { ' expand='false'> {
            </fold>return city;<fold text=' }' expand='false'>
        }</fold>

        String getAddress()<fold text=' { ' expand='false'> {
            </fold>return address;<fold text=' }' expand='false'>
        }</fold>

        String getZip()<fold text=' { ' expand='false'> {
            </fold>return zip;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static class Request <fold text='{...}' expand='true'>{
        String getEmail()<fold text=' { ' expand='false'> {
            </fold>return null;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static class Info <fold text='{...}' expand='true'>{
        String getEmail()<fold text=' { ' expand='false'> {
            </fold>return null;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static class Requirement <fold text='{...}' expand='true'>{
        boolean isEmail()<fold text=' { ' expand='false'> {
            </fold>return true;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static class MyStringUtils <fold text='{...}' expand='true'>{
        boolean isBlank(String value)<fold text=' { ' expand='false'> {
            </fold>return value == null;<fold text=' }' expand='false'>
        }</fold>
    }</fold>
}
