package net.mekomsolutions.ha.migration;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Builder;
import lombok.Getter;
import net.mekomsolutions.ha.migration.model.BaseEntity;

// The DB Sync receiver needs the target class before it can deserialize the model.
@Builder
@JsonPropertyOrder({ "tableToSyncModelClass", "model", "metadata" })
public class SyncModel {
	
	@Getter
	private String tableToSyncModelClass;
	
	@Getter
	private BaseEntity model;
	
	@Getter
	private SyncMetadata metadata;
	
	@Override
	public String toString() {
		return "{tableToSyncModelClass=" + tableToSyncModelClass + ", identifier=" + model.getUuid() + ", metadata="
		        + metadata + "}";
	}
	
}
