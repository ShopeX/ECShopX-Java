package cn.shopex.ecshopx.members.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.members.mapper.SubscribeNoticeMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
class PresaleStartNoticeMatchServiceTest {

	@Mock private SubscribeNoticeMapper subscribeNoticeMapper;
	@Mock private StringRedisTemplate sharedStringRedisTemplate;
	@Mock private HashOperations<String, Object, Object> hashOperations;

	@InjectMocks private PresaleStartNoticeMatchService service;

	@BeforeEach
	void initMybatisLambdaCache() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), SubscribeNotice.class);
	}

	@Test
	void listPending_returnsMapperRows() {
		SubscribeNotice row = new SubscribeNotice();
		row.setSubId(1L);
		when(subscribeNoticeMapper.selectList(any())).thenReturn(List.of(row));
		assertThat(service.listPending(1L, 10L, "wechat")).containsExactly(row);
	}

	@Test
	void markSuccess_updatesStatusAndClearsRedis() {
		SubscribeNotice row = new SubscribeNotice();
		row.setSubId(7L);
		row.setCompanyId(1L);
		row.setUserId(9L);
		row.setRelId(10L);
		row.setSource("wechat");
		when(subscribeNoticeMapper.selectList(any())).thenReturn(List.of(row));
		when(sharedStringRedisTemplate.opsForHash()).thenReturn(hashOperations);

		service.markSuccess(1L, 10L);

		verify(subscribeNoticeMapper).update(eq(null), any());
		verify(hashOperations).delete("presaleStartNoticeSub:1:10", "9");
	}
}
