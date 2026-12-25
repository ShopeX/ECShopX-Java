package cn.shopex.ecshopx.orders.service.remarkpreset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderRemarkPreset;
import cn.shopex.ecshopx.orders.mapper.OrderRemarkPresetMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderRemarkPresetAdminServiceTest {

	@Mock
	private OrderRemarkPresetMapper mapper;

	@Mock
	private OrderRemarkPresetLangSupport langSupport;

	private OrderRemarkPresetAdminService service;

	@BeforeAll
	static void initTableInfo() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderRemarkPreset.class);
	}

	@BeforeEach
	void setUp() {
		service = new OrderRemarkPresetAdminService(mapper, langSupport);
	}

	private static OrderRemarkPreset row(long id, long companyId, String content, int sort) {
		OrderRemarkPreset p = new OrderRemarkPreset();
		p.setId(id);
		p.setCompanyId(companyId);
		p.setContent(content);
		p.setSort(sort);
		p.setCreatedAt(LocalDateTime.of(2026, 12, 25, 10, 0));
		p.setUpdatedAt(LocalDateTime.of(2026, 12, 25, 10, 0));
		return p;
	}

	@Test
	void createValidatesBlankAndMaxLength() {
		assertThatThrownBy(() -> service.create(1L, "   ", "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessage("备注内容必填");

		String over150 = "a".repeat(151);
		assertThatThrownBy(() -> service.create(1L, over150, "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessage("字数请不要超过150个！");
	}

	@Test
	void createDefaultLangRejectsDuplicateAndAppendsSort() {
		when(langSupport.resolveLang("zh-CN")).thenReturn("zh-CN");
		when(langSupport.isDefaultLang("zh-CN")).thenReturn(true);
		when(mapper.selectList(any())).thenReturn(List.of(row(1L, 10L, "工作日送货", 3)));
		when(langSupport.loadContentOverrides(10L, List.of(1L), "zh-CN")).thenReturn(Map.of());

		assertThatThrownBy(() -> service.create(10L, "工作日送货", "zh-CN"))
				.isInstanceOf(ResourceException.class)
				.hasMessage("该备注预设已存在");

		doAnswer(
						inv -> {
							OrderRemarkPreset inserted = inv.getArgument(0);
							inserted.setId(2L);
							return 1;
						})
				.when(mapper)
				.insert(any(OrderRemarkPreset.class));

		Map<String, Object> created = service.create(10L, " 送货前请电话联系 ", "zh-CN");
		assertThat(created.get("id")).isEqualTo(2L);
		assertThat(created.get("content")).isEqualTo("送货前请电话联系");
		assertThat(created.get("sort")).isEqualTo(4);

		ArgumentCaptor<OrderRemarkPreset> cap = ArgumentCaptor.forClass(OrderRemarkPreset.class);
		verify(mapper).insert(cap.capture());
		assertThat(cap.getValue().getContent()).isEqualTo("送货前请电话联系");
		verify(langSupport).saveContent(10L, 2L, "送货前请电话联系", "zh-CN");
	}

	@Test
	void createNonDefaultLangWritesPlaceholderToMainTableAndTranslationToLangTable() {
		when(langSupport.resolveLang("ko-KR")).thenReturn("ko-KR");
		when(langSupport.isDefaultLang("ko-KR")).thenReturn(false);
		when(mapper.selectList(any())).thenReturn(List.of());
		doAnswer(
						inv -> {
							OrderRemarkPreset inserted = inv.getArgument(0);
							inserted.setId(5L);
							return 1;
						})
				.when(mapper)
				.insert(any(OrderRemarkPreset.class));

		Map<String, Object> created = service.create(10L, "문 앞에 놓아주세요", "ko-KR");
		assertThat(created.get("content")).isEqualTo("문 앞에 놓아주세요");

		ArgumentCaptor<OrderRemarkPreset> cap = ArgumentCaptor.forClass(OrderRemarkPreset.class);
		verify(mapper).insert(cap.capture());
		assertThat(cap.getValue().getContent()).isEqualTo("");
		verify(langSupport).saveContent(10L, 5L, "문 앞에 놓아주세요", "ko-KR");
	}

	@Test
	void updateNonDefaultLangDoesNotOverwriteMainTableContent() {
		OrderRemarkPreset existing = row(5L, 10L, "工作日送货", 1);
		when(langSupport.resolveLang("ko-KR")).thenReturn("ko-KR");
		when(langSupport.isDefaultLang("ko-KR")).thenReturn(false);
		when(mapper.selectList(any())).thenReturn(List.of(existing));
		when(langSupport.loadContentOverrides(10L, List.of(5L), "ko-KR"))
				.thenReturn(Map.of(5L, "평일 배송"));

		Map<String, Object> updated = service.update(10L, 5L, "배송 전 연락", "ko-KR");
		assertThat(updated.get("content")).isEqualTo("배송 전 연락");
		verify(mapper, never()).update(eq(null), any(LambdaUpdateWrapper.class));
		verify(langSupport).updateContent(10L, 5L, "배송 전 연락", "ko-KR");
	}

	@Test
	void listFiltersByEffectiveLanguageContentAndPaginates() {
		List<OrderRemarkPreset> rows =
				List.of(row(1L, 10L, "工作日送货", 1), row(2L, 10L, "送货前请电话联系", 2));
		when(langSupport.resolveLang("ko-KR")).thenReturn("ko-KR");
		when(mapper.selectList(any())).thenReturn(rows);
		when(langSupport.loadContentOverrides(10L, List.of(1L, 2L), "ko-KR"))
				.thenReturn(Map.of(1L, "평일 배송", 2L, "배송 전 전화"));

		Map<String, Object> result = service.list(10L, "전화", 1, 10, "ko-KR");
		assertThat(result.get("total_count")).isEqualTo(1);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) result.get("list");
		assertThat(list).hasSize(1);
		assertThat(list.get(0).get("content")).isEqualTo("배송 전 전화");
	}

	@Test
	void moveSwapsAdjacentSortAndIsIdempotentAtBoundaries() {
		List<OrderRemarkPreset> rows =
				List.of(row(1L, 10L, "A", 1), row(2L, 10L, "B", 2));
		when(mapper.selectList(any())).thenReturn(rows);

		assertThat(service.move(10L, 1L, "up")).containsEntry("status", true);
		verify(mapper, never()).update(eq(null), any(LambdaUpdateWrapper.class));

		assertThat(service.move(10L, 2L, "up")).containsEntry("status", true);
		verify(mapper, org.mockito.Mockito.times(2)).update(eq(null), any(LambdaUpdateWrapper.class));

		assertThatThrownBy(() -> service.move(10L, 1L, "left"))
				.isInstanceOf(ResourceException.class)
				.hasMessage("排序方向无效");
	}

	@Test
	void deleteRemovesRowAndCleansAllLanguages() {
		when(mapper.selectOne(any())).thenReturn(row(3L, 10L, "A", 1));
		Map<String, Object> res = service.delete(10L, 3L);
		assertThat(res).containsEntry("status", true);
		verify(mapper).deleteById(3L);
		verify(langSupport).deleteAllLangs(10L, 3L);
	}
}