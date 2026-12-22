package cn.shopex.ecshopx.kaquan.service.discount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.kaquan.domain.UserDiscount;
import cn.shopex.ecshopx.kaquan.mapper.UserDiscountMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserDiscountValidCountForMemberFrozenTest {

	@Mock
	private UserDiscountMapper userDiscountMapper;

	@BeforeAll
	static void initTable() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), UserDiscount.class);
	}

	@Test
	@DisplayName("会员可用优惠券数排除已冻结券")
	void validCountExcludesFrozenCoupons() {
		when(userDiscountMapper.selectCount(any())).thenReturn(94L);
		UserDiscountValidCountForMemberService service = new UserDiscountValidCountForMemberService(userDiscountMapper);

		long count = service.countValidForMember(38L, 278L);

		assertThat(count).isEqualTo(94L);
		@SuppressWarnings("unchecked")
		ArgumentCaptor<LambdaQueryWrapper<UserDiscount>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
		org.mockito.Mockito.verify(userDiscountMapper).selectCount(captor.capture());
		AbstractWrapper<?, ?, ?> wrapper = captor.getValue();
		String sql = wrapper.getSqlSegment();
		assertThat(sql).contains("lock_order_id");
	}
}
