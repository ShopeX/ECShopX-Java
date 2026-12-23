package cn.shopex.ecshopx.goods.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class ItemsRepositoryUrlKeyTest {

	@BeforeAll
	static void initMybatisPlusTableInfo() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
	}

	@Mock
	private ItemsMapper itemsMapper;

	private ItemsRepository repository;

	@BeforeEach
	void setUp() {
		repository = new ItemsRepository(itemsMapper);
	}

	@Test
	void findItemIdByCompanyAndUrlKey_returnsMatchedIdOrNull() {
		assertNull(repository.findItemIdByCompanyAndUrlKey(1L, ""));

		Items hit = new Items();
		hit.setItemId(6763L);
		when(itemsMapper.selectOne(any())).thenReturn(hit);
		assertEquals(6763L, repository.findItemIdByCompanyAndUrlKey(1L, "openmove"));
	}

	@Test
	void existsUrlKeyExcludingItems_returnsTrueWhenOtherRowMatches() {
		assertFalse(repository.existsUrlKeyExcludingItems(1L, null, List.of()));

		Items conflict = new Items();
		conflict.setItemId(999L);
		when(itemsMapper.selectOne(any())).thenReturn(conflict);
		assertTrue(repository.existsUrlKeyExcludingItems(1L, "openmove", List.of(101L, 102L)));
	}

	@Test
	void syncUrlKeyForGoodsSkus_clearsSiblingsBeforeSettingDefaultSku() {
		repository.syncUrlKeyForGoodsSkus(1L, List.of(101L, 102L, 103L), 102L, "openmove");

		InOrder inOrder = Mockito.inOrder(itemsMapper);
		inOrder.verify(itemsMapper, times(2)).update(isNull(), any());
	}

	@Test
	void syncUrlKeyForGoodsSkus_explicitNull_updatesDefaultSkuWithoutSkipping() {
		repository.syncUrlKeyForGoodsSkus(1L, List.of(101L), 101L, null);
		verify(itemsMapper, times(1)).update(isNull(), any());
	}

	@Test
	void syncUrlKeyForGoodsSkus_duplicateKeyException_translatesToResourceException() {
		when(itemsMapper.update(isNull(), any())).thenThrow(new DuplicateKeyException("uk_company_urlkey"));

		ResourceException ex =
				assertThrows(
						ResourceException.class,
						() -> repository.syncUrlKeyForGoodsSkus(1L, List.of(101L), 101L, "openmove"));
		assertTrue(ex.getMessage().contains("openmove"));
	}
}
