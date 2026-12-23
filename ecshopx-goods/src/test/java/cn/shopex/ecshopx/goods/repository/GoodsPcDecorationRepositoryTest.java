package cn.shopex.ecshopx.goods.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.pcdecoration.GoodsPcDecoration;
import cn.shopex.ecshopx.goods.mapper.pcdecoration.GoodsPcDecorationMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

class GoodsPcDecorationRepositoryTest {

	private GoodsPcDecorationMapper mapper;
	private GoodsPcDecorationRepository repository;

	@BeforeEach
	void setUp() {
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(new MybatisConfiguration(), ""),
				GoodsPcDecoration.class);
		mapper = mock(GoodsPcDecorationMapper.class);
		repository = new GoodsPcDecorationRepository(mapper);
	}

	@Test
	void saveWithOptimisticLock_insertsVersionOneWhenNoExistingRow() {
		when(mapper.selectOne(any())).thenReturn(null);
		when(mapper.insert(any(GoodsPcDecoration.class))).thenReturn(1);

		GoodsPcDecoration saved =
				repository.saveWithOptimisticLock(1L, 1001L, 0L, 1, "[{\"id\":\"w1\"}]", 1, null);

		assertThat(saved.getVersion()).isEqualTo(1);
		assertThat(saved.getWidgetCount()).isEqualTo(1);
		assertThat(saved.getIsEnabled()).isEqualTo(1);
		verify(mapper).insert(any(GoodsPcDecoration.class));
	}

	@Test
	void saveWithOptimisticLock_throwsConflictOnDuplicateInsertRace() {
		when(mapper.selectOne(any())).thenReturn(null);
		when(mapper.insert(any(GoodsPcDecoration.class))).thenThrow(new DuplicateKeyException("dup"));

		assertThatThrownBy(
						() -> repository.saveWithOptimisticLock(1L, 1001L, 0L, 1, "[]", 0, null))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("已被其他人创建");
	}

	@Test
	void saveWithOptimisticLock_throwsConflictWhenExpectedVersionMismatch() {
		GoodsPcDecoration existing = new GoodsPcDecoration();
		existing.setId(99L);
		existing.setCompanyId(1L);
		existing.setGoodsId(1001L);
		existing.setDistributorId(0L);
		existing.setVersion(4);
		when(mapper.selectOne(any())).thenReturn(existing);

		assertThatThrownBy(
						() -> repository.saveWithOptimisticLock(1L, 1001L, 0L, 1, "[]", 0, 3))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("已被其他人修改");
	}

	@Test
	void saveWithOptimisticLock_incrementsVersionWhenCasSucceeds() {
		GoodsPcDecoration existing = new GoodsPcDecoration();
		existing.setId(99L);
		existing.setCompanyId(1L);
		existing.setGoodsId(1001L);
		existing.setDistributorId(0L);
		existing.setVersion(4);
		when(mapper.selectOne(any())).thenReturn(existing);
		when(mapper.update(isNull(), any())).thenReturn(1);

		GoodsPcDecoration updated =
				repository.saveWithOptimisticLock(1L, 1001L, 0L, 1, "[{\"id\":\"w1\"}]", 1, 4);

		assertThat(updated.getVersion()).isEqualTo(5);
		assertThat(updated.getWidgetCount()).isEqualTo(1);
	}
}
