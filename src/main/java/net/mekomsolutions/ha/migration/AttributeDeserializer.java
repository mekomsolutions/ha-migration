package net.mekomsolutions.ha.migration;

import static net.mekomsolutions.ha.migration.Constants.PROP_ETHNICITY_ANSWERS_CONCEPT_UUIDS;
import static net.mekomsolutions.ha.migration.Constants.PROP_IGSS_ANSWERS_CONCEPT_UUIDS;
import static net.mekomsolutions.ha.migration.Constants.PROP_MARITAL_STATUS_ANSWERS_CONCEPT_UUIDS;

import java.util.HashMap;
import java.util.Map;

import org.springframework.core.env.Environment;

import net.mekomsolutions.ha.migration.model.PersonAttribute;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * Custom deserializer for converting string identifiers into {@link PersonAttribute} objects. The
 * deserialization behavior can be customized through the {@link Identifier} annotation on the
 * field. The deserialization process supports contextual initialization based on the field
 * properties annotated with {@link Identifier}.
 */
public class AttributeDeserializer extends StdDeserializer<PersonAttribute> {
	
	private static Environment env;
	
	private static Map<String, String> maritalStatusValueConceptUuidMap;
	
	private static Map<String, String> ethnicityValueConceptUuidMap;
	
	private static Map<String, String> igssValueConceptUuidMap;
	
	private final String attributeTypeUuid;
	
	private final boolean isNumber;
	
	private final Map<String, String> valueConceptUuidMap;
	
	public AttributeDeserializer() {
		this(null, false, Map.of());
	}
	
	public AttributeDeserializer(String attributeTypeUuid) {
		this(attributeTypeUuid, false, Map.of());
	}
	
	public AttributeDeserializer(String attributeTypeUuid, boolean isNumber) {
		this(attributeTypeUuid, isNumber, Map.of());
	}
	
	private AttributeDeserializer(String attributeTypeUuid, boolean isNumber, Map<String, String> valueConceptUuidMap) {
		super(PersonAttribute.class);
		this.attributeTypeUuid = attributeTypeUuid;
		this.isNumber = isNumber;
		this.valueConceptUuidMap = valueConceptUuidMap;
	}
	
	@Override
	public ValueDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
		Attribute annotation = property.getAnnotation(Attribute.class);
		final String propName = annotation.typePropertyName();
		if (env == null) {
			env = Context.getBean(Environment.class);
		}
		
		Map<String, String> valueConceptUuidMap = getValueConceptUuidMap(propName);
		return new AttributeDeserializer(env.getProperty(propName), annotation.isNumber(), valueConceptUuidMap);
	}
	
	private Map<String, String> getValueConceptUuidMap(String propName) {
		if (Constants.PROP_ATTR_TYPE_UUID_MARITAL_STATUS.equals(propName)) {
			if (maritalStatusValueConceptUuidMap == null) {
				maritalStatusValueConceptUuidMap = parseMappings(env.getProperty(PROP_MARITAL_STATUS_ANSWERS_CONCEPT_UUIDS));
			}
			
			return maritalStatusValueConceptUuidMap;
		} else if (Constants.PROP_ATTR_TYPE_UUID_ETHNICITY.equals(propName)) {
			if (ethnicityValueConceptUuidMap == null) {
				ethnicityValueConceptUuidMap = parseMappings(env.getProperty(PROP_ETHNICITY_ANSWERS_CONCEPT_UUIDS));
			}
			
			return ethnicityValueConceptUuidMap;
		} else if (Constants.PROP_ATTR_TYPE_UUID_IGSS.equals(propName)) {
			if (igssValueConceptUuidMap == null) {
				igssValueConceptUuidMap = parseMappings(env.getProperty(PROP_IGSS_ANSWERS_CONCEPT_UUIDS));
			}
			
			return igssValueConceptUuidMap;
		}
		
		return Map.of();
	}
	
	@Override
	public PersonAttribute deserialize(JsonParser p, DeserializationContext ctxt) {
		final String value = p.getText();
		if (value == null) {
			return null;
		}
		
		if (isNumber) {
			try {
				Double.parseDouble(value);
			}
			catch (NumberFormatException e) {
				return null;
			}
		}
		
		PersonAttribute attribute = new PersonAttribute();
		attribute.setValue(valueConceptUuidMap.getOrDefault(value, value));
		attribute.setAttributeTypeUuid(attributeTypeUuid);
		attribute.setPersonAttributeTypeUuid(Constants.SYNC_CLASS_ATTRIB_TYPE_LIGHT + "(" + attributeTypeUuid + ")");
		attribute.setCreatorUuid(Constants.SYNC_CLASS_USER_LIGHT + "(" + Constants.DAEMON_USER_UUID + ")");
		attribute.setDateCreated(Processor.date);
		return attribute;
	}
	
	private Map<String, String> parseMappings(String mappings) {
		Map<String, String> result = new HashMap<>();
		for (String mapping : mappings.split(",")) {
			final String[] pair = mapping.trim().split(":", -1);
			result.put(pair[0].trim(), pair[1].trim());
		}
		
		return Map.copyOf(result);
	}
	
}
