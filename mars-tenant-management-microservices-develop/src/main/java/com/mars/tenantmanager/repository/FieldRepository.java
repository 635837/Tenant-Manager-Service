package com.mars.tenantmanager.repository;

import com.mars.tenantmanager.model.FieldEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface FieldRepository extends JpaRepository<FieldEntity, Long>, JpaSpecificationExecutor<FieldEntity> {

	@Query("select f from FieldEntity f where f.sectionId=?1")
	List<FieldEntity> getFieldsBySection(Long sectionId);

	@Query("select f from FieldEntity f where f.sectionId in (?1)")
	List<FieldEntity> findBySectionIdIn(List<Long> sectionIds);

	@Modifying
	@Query("DELETE FROM FieldEntity WHERE sectionId = ?1 ")
	void deleteBySectionId(Long sectionId);

	@Query(value = (
			"select KEY_IDENTIFIER as keyIdentifier, FIELD_TYPE as fieldType, FIELD_DATA_TYPE as fieldDataType, MAX_LENGTH as maxLength, MIN_LENGTH as minLength,"
					+ " REQ_ERROR_MSG as errMsg , DATA_FORMAT as dataFormat, REQUIRED_IND as required, MIN_LENGTH_ERROR_MSG as minLengthErrorMsg,"
					+ " FORMAT_ERROR_MSG as formatErrorMsg, HELPER_TEXT as helperText from FIELDS WHERE SECTION_ID in"
					+ " (SELECT SECTION_ID FROM SECTION WHERE  PAGE_ID IN (SELECT PAGE_ID FROM PAGE WHERE PROJECT_ID=?1)) and"
					+ " (FIELD_TYPE <> 'Label' or FIELD_TYPE is null) and (MAX_LENGTH  >= 0  and MIN_LENGTH >= 0) and (REQ_ERROR_MSG is not null and REQ_ERROR_MSG != '')"), nativeQuery = true)
	List<Map<String, Object>> fetchFieldsByProjectId(Long projectId);

	@Query(value = (
			"select KEY_IDENTIFIER as keyIdentifier, FIELD_TYPE as fieldType, FIELD_DATA_TYPE as fieldDataType, MAX_LENGTH as maxLength, MIN_LENGTH as minLength,"
					+ " REQ_ERROR_MSG as errMsg , DATA_FORMAT as dataFormat, REQUIRED_IND as required, MIN_LENGTH_ERROR_MSG as minLengthErrorMsg,"
					+ " FORMAT_ERROR_MSG as formatErrorMsg, HELPER_TEXT as helperText from FIELDS WHERE KEY_IDENTIFIER = ?2 and SECTION_ID in"
					+ " (SELECT SECTION_ID FROM SECTION WHERE  PAGE_ID IN (SELECT PAGE_ID FROM PAGE WHERE PROJECT_ID=?1))  and (FIELD_TYPE <> 'Label' or FIELD_TYPE is null)"
					+ " and (MAX_LENGTH  >= 0  and MIN_LENGTH >= 0) and (REQ_ERROR_MSG is not null and REQ_ERROR_MSG != '')"), nativeQuery = true)
	List<Map<String, Object>> fetchFieldsByFieldName(Long projectId, String fieldName);

}
