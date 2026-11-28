package data;

import <fold text='...' expand='false'>org.apache.commons.lang3.StringUtils;

import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;</fold>

@SuppressWarnings("ALL")
public class NullOrBlankTestData {

    public void blankChecks(String text, Customer customer) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>boolean</fold> qualified = <fold text='' expand='false'>StringUtils.isBlank(</fold>text<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> staticImport = <fold text='' expand='false'>isBlank(</fold>text<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> hasContent = <fold text='' expand='false'>StringUtils.isNotBlank(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> negated = <fold text='' expand='false'>!StringUtils.isBlank(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> springText = <fold text='' expand='false'>org.springframework.util.StringUtils.hasText(</fold>text<fold text='.isNotBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> springLength = <fold text='' expand='false'>org.springframework.util.StringUtils.hasLength(</fold>text<fold text='.isNotEmpty()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> fromGetter = <fold text='' expand='false'>StringUtils.isBlank(</fold>customer.<fold text='c' expand='false'>getC</fold>ity<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
    }</fold>

    public void validate(Customer customer) <fold text='{...}' expand='true'>{
        <fold text='require' expand='false'>if </fold>(customer <fold text='!=' expand='false'>==</fold> null
                <fold text='&& !' expand='false'>|| </fold><fold text='' expand='false'>isBlank(</fold>customer.getCity()<fold text='.isNullOrBlank()' expand='false'>)</fold>
                <fold text='&& !' expand='false'>|| </fold><fold text='' expand='false'>isBlank(</fold>customer.getAddress()<fold text='.isNullOrBlank()' expand='false'>)</fold>
                <fold text='&& !' expand='false'>|| </fold><fold text='' expand='false'>isBlank(</fold>customer.getZip()<fold text='.isNullOrBlank()' expand='false'>)</fold>) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"incomplete customer"<fold text=' ' expand='false'>);
        </fold>}</fold>
    }</fold>

    public void ownerNullCheck(Customer customer, Request request, Info info, Requirement required) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>boolean</fold> blankName = <fold text='' expand='false'>customer == null || isBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> emptyName = <fold text='' expand='false'>customer == null || StringUtils.isEmpty(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrEmpty()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> emptyNameCall = <fold text='' expand='false'>customer == null || </fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold>.<fold text='isNullOrEmpty' expand='false'>isEmpty</fold>();
        <fold text='val' expand='false'>boolean</fold> emptyNameField = <fold text='' expand='false'>customer == null || </fold>customer<fold text='?.' expand='false'>.</fold>name.<fold text='isNullOrEmpty' expand='false'>isEmpty</fold>();
        <fold text='val' expand='false'>boolean</fold> hasName = <fold text='!' expand='false'>customer != null && isNotBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> hasNameNegated = <fold text='!' expand='false'>customer != null && !isBlank(</fold>customer<fold text='?.' expand='false'>.</fold><fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> hasNameField = <fold text='!' expand='false'>customer != null && StringUtils.isNotBlank(</fold>customer<fold text='?.' expand='false'>.</fold>name<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='check(!' expand='false'>if (</fold>required.<fold text='e' expand='false'>isE</fold>mail<fold text='' expand='false'>()</fold>
                <fold text='|| !' expand='false'>&& </fold><fold text='' expand='false'>isBlank(</fold>request.getEmail()<fold text='.isNullOrBlank()' expand='false'>)</fold>
                <fold text='||' expand='false'>&&</fold> (info <fold text='!=' expand='false'>==</fold> null <fold text='&& !' expand='false'>|| </fold><fold text='' expand='false'>isBlank(</fold>info.getEmail()<fold text='.isNullOrBlank()' expand='false'>)</fold>)) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"email missing"<fold text=' ' expand='false'>);
        </fold>}</fold>
    }</fold>

    public void notFolded(Customer customer, Customer other, Request request, MyStringUtils utils) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>boolean</fold> differentOwner = customer == null || <fold text='' expand='false'>isBlank(</fold>other.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> twoHops = customer == null || <fold text='' expand='false'>isBlank(</fold>customer.<fold text='a' expand='false'>getA</fold>ddress<fold text='' expand='false'>()</fold>.trim()<fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> wrongPairing = customer != null && <fold text='' expand='false'>isBlank(</fold>customer.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNullOrBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> wrongPairingNotBlank = customer == null || <fold text='' expand='false'>isNotBlank(</fold>customer.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold><fold text='.isNotBlank()' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> ownClass = utils.isBlank(request.<fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold>);
        <fold text='val' expand='false'>boolean</fold> concatenated = isBlank<fold text='("${' expand='false'>(</fold>request.<fold text='e' expand='false'>getE</fold>mail<fold text='' expand='false'>()</fold><fold text='}' expand='false'> + "</fold>x");
    }</fold>

    <fold text='@Getter s' expand='false'>s</fold>tatic class Customer <fold text='{...}' expand='true'>{
        String name;
        String city;
        String address;
        String zip;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>String getName()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>name<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>String getCity()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>city<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>String getAddress()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>address<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>String getZip()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>zip<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>
    }</fold>

    static class Request <fold text='{...}' expand='true'>{
        String getEmail()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>null<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class Info <fold text='{...}' expand='true'>{
        String getEmail()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>null<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class Requirement <fold text='{...}' expand='true'>{
        boolean isEmail()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>true<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class MyStringUtils <fold text='{...}' expand='true'>{
        boolean isBlank(String value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>value == null<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>
}
