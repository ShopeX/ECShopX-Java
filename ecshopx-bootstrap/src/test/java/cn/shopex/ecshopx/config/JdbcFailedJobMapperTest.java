/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.dispatch.FailedJobEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
class JdbcFailedJobMapperTest {

	@Mock private JdbcTemplate jdbcTemplate;

	@Test
	@DisplayName("insert 写入 failed_jobs 并回填主键")
	void insert_persistsRowAndSetsGeneratedId() {
		when(jdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
				.thenAnswer(
						invocation -> {
							KeyHolder kh = invocation.getArgument(1);
							kh.getKeyList().add(java.util.Map.of("GENERATED_KEY", 99L));
							return 1;
						});
		JdbcFailedJobMapper mapper = new JdbcFailedJobMapper(jdbcTemplate);
		FailedJobEntity entity = new FailedJobEntity();
		entity.setMessageName("job:x");
		entity.setStatus("OPEN");

		assertThat(mapper.insert(entity)).isEqualTo(1);
		assertThat(entity.getId()).isEqualTo(99L);
	}

	@Test
	@DisplayName("findById 查询持久化失败记录")
	void findById_queriesByPrimaryKey() {
		FailedJobEntity row = new FailedJobEntity();
		row.setId(7L);
		row.setMessageName("job:x");
		row.setStatus("OPEN");
		when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(7L))).thenReturn(List.of(row));

		JdbcFailedJobMapper mapper = new JdbcFailedJobMapper(jdbcTemplate);
		assertThat(mapper.findById(7L).getMessageName()).isEqualTo("job:x");
	}

	@Test
	@DisplayName("markResolved 仅更新 OPEN 行")
	void markResolved_updatesOpenRows() {
		when(jdbcTemplate.update(anyString(), eq("t1"), eq(5L))).thenReturn(1);
		JdbcFailedJobMapper mapper = new JdbcFailedJobMapper(jdbcTemplate);

		assertThat(mapper.markResolved(5L, "t1")).isEqualTo(1);
		ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
		verify(jdbcTemplate).update(sql.capture(), eq("t1"), eq(5L));
		assertThat(sql.getValue()).containsIgnoringCase("status = 'OPEN'");
	}
}
