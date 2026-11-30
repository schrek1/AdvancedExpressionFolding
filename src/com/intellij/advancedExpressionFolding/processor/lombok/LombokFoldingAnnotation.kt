package com.intellij.advancedExpressionFolding.processor.lombok

import java.util.*
import java.util.EnumSet.of

enum class LombokFoldingAnnotation(val annotation: String) {
    SERIAL("@Serial"),
    LOMBOK_LOG("@Log"),
    LOMBOK_SLF4J("@Slf4j"),
    LOMBOK_XSLF4J("@XSlf4j"),
    LOMBOK_LOG4J("@Log4j"),
    LOMBOK_LOG4J2("@Log4j2"),
    LOMBOK_COMMONS_LOG("@CommonsLog"),
    LOMBOK_JBOSS_LOG("@JBossLog"),
    LOMBOK_FLOGGER("@Flogger"),

    LOMBOK_GETTER("@Getter"),
    LOMBOK_SETTER("@Setter"),
    LOMBOK_WITH("@With"),
    LOMBOK_EQUALS("@Equals"),
    LOMBOK_HASHCODE("@HashCode"),
    LOMBOK_TO_STRING("@ToString"),
    LOMBOK_BUILDER("@HasBuilder"),
    LOMBOK_EXACT_BUILDER("@Builder"),
    LOMBOK_UTILITY_CLASS("@UtilityClass"),

    LOMBOK_NO_ARGS_CONSTRUCTOR("@NoArgsConstructor"),
    LOMBOK_ALL_ARGS_CONSTRUCTOR("@AllArgsConstructor"),
    LOMBOK_REQUIRED_ARGS_CONSTRUCTOR("@RequiredArgsConstructor"),

    LOMBOK_POST_CONSTRUCTOR("@PostConstructor"),
    LOMBOK_DELEGATE("@Delegate"),
    LOMBOK_STANDARD_EXCEPTION("@StandardException"),

    LOMBOK_DATA("@Data") {
        override fun children() = of(LOMBOK_GETTER, LOMBOK_SETTER, LOMBOK_EQUALS, LOMBOK_HASHCODE)!!
    },
    LOMBOK_VALUE("@Value") {
        override fun children() = of(LOMBOK_GETTER, LOMBOK_REQUIRED_ARGS_CONSTRUCTOR, LOMBOK_EQUALS, LOMBOK_HASHCODE)!!
    },
    LOMBOK_EQUALS_AND_HASHCODE("@EqualsAndHashCode") {
        override fun children() = of(LOMBOK_EQUALS, LOMBOK_HASHCODE)!!
    },


    ;

    open fun children(): EnumSet<LombokFoldingAnnotation>? = null
}
