package cn.shopex.ecshopx.goods.service.order.normal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnlineInventoryRuleConsumerPortImplTest {

	@Mock private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;

	@InjectMocks private OnlineInventoryRuleConsumerPortImpl port;

	@Test
	void delegatesRuleConsumerFlagToResolver() {
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(38L)).thenReturn(true);
		assertThat(port.isOnlineInventoryRuleConsumerEnabled(38L)).isTrue();
		when(itemsCategoryDistributorIdResolver.isOnlineInventoryRuleConsumerEnabled(39L)).thenReturn(false);
		assertThat(port.isOnlineInventoryRuleConsumerEnabled(39L)).isFalse();
	}
}
