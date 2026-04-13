package com.mars.tenantmanager.util;

import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class TemplatesV2ConfigUtilityTest {

	@InjectMocks

	private TemplatesV2ConfigUtility templatesV2ConfigUtility;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper tmDozerMapper;

	@Mock
	private UITemplatesRepositoryV2 uiTemplatesRepositoryV2;

	@Test
	void getTemplatesByPageIdTest() {

		List<UITemplatesEntityV2> templatesEntityV2s = new ArrayList<>();
		UITemplatesEntityV2 templatesEntity = new UITemplatesEntityV2();
		templatesEntity.setTemplateId(1L);
		templatesEntityV2s.add(templatesEntity);

		when(uiTemplatesRepositoryV2.findByPageId(1L)).thenReturn(templatesEntityV2s);

		assertEquals(1, templatesV2ConfigUtility.getTemplatesForPage(1L).size());
	}

}
