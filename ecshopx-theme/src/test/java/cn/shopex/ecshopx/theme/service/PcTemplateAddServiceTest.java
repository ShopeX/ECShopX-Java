package cn.shopex.ecshopx.theme.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.config.LangueProperties;
import cn.shopex.ecshopx.companys.service.CommonLangModWriteService;
import cn.shopex.ecshopx.theme.api.admin.v1.dto.PcTemplateAddRequest;
import cn.shopex.ecshopx.theme.domain.ThemePcTemplate;
import cn.shopex.ecshopx.theme.mapper.ThemePcTemplateMapper;
import cn.shopex.ecshopx.theme.support.ThemePcTemplateRowMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PcTemplateAddServiceTest {

	@Mock
	private ThemePcTemplateMapper themePcTemplateMapper;

	@Mock
	private CommonLangModWriteService commonLangModWriteService;

	private LangueProperties langueProperties;
	private PcTemplateAddService service;

	@BeforeEach
	void setUp() {
		langueProperties = new LangueProperties();
		langueProperties.setDefaultLang("zh-CN");
		service =
				new PcTemplateAddService(
						themePcTemplateMapper,
						new ThemePcTemplateRowMapper(),
						commonLangModWriteService,
						langueProperties);
	}

	@Test
	void addNonDefaultLangWritesTitleOnMainTableAndLangMod() {
		when(themePcTemplateMapper.insert(any(ThemePcTemplate.class)))
				.thenAnswer(
						inv -> {
							ThemePcTemplate e = inv.getArgument(0);
							e.setThemePcTemplateId(100L);
							return 1;
						});
		when(themePcTemplateMapper.selectCount(any())).thenReturn(0L);

		PcTemplateAddRequest req = new PcTemplateAddRequest();
		req.setTemplateTitle("한국어 제목");
		req.setTemplateDescription("설명");
		req.setPageType("index");

		Map<String, Object> row = service.add(38L, "ko-KR", req);

		ArgumentCaptor<ThemePcTemplate> insertCaptor = ArgumentCaptor.forClass(ThemePcTemplate.class);
		verify(themePcTemplateMapper).insert(insertCaptor.capture());
		ThemePcTemplate inserted = insertCaptor.getValue();
		assertThat(inserted.getTemplateTitle()).isEqualTo("한국어 제목");
		assertThat(inserted.getTemplateDescription()).isEqualTo("설명");

		verify(commonLangModWriteService)
				.saveLang(eq(38), any(), eq("theme_pc_template"), eq(100), eq("theme_pc_template"), eq("ko-KR"));

		assertThat(row.get("template_title")).isEqualTo("한국어 제목");
		assertThat(row.get("template_description")).isEqualTo("설명");
	}
}