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

package cn.shopex.ecshopx.members.service;

import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.members.mapper.SubscribeNoticeMapper;
import cn.shopex.ecshopx.members.service.wxapp.PresaleStartNoticeSubscribeRedisKeys;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** Pending subscribers + SUCCESS 收口（ECX-11314）。 */
@Service
public class PresaleStartNoticeMatchService {

	private final SubscribeNoticeMapper subscribeNoticeMapper;
	private final StringRedisTemplate sharedStringRedisTemplate;

	public PresaleStartNoticeMatchService(
			SubscribeNoticeMapper subscribeNoticeMapper,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate) {
		this.subscribeNoticeMapper = subscribeNoticeMapper;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
	}

	public List<SubscribeNotice> listPending(long companyId, long goodsId, String source) {
		return subscribeNoticeMapper.selectList(
				basePendingQuery(companyId, goodsId).eq(SubscribeNotice::getSource, source));
	}

	public void markSuccess(long companyId, long goodsId) {
		List<SubscribeNotice> matched = subscribeNoticeMapper.selectList(basePendingQuery(companyId, goodsId));
		if (matched.isEmpty()) {
			return;
		}
		List<Long> subIds = new ArrayList<>(matched.size());
		for (SubscribeNotice row : matched) {
			if (row.getSubId() != null) {
				subIds.add(row.getSubId());
			}
			clearRedis(row);
		}
		if (subIds.isEmpty()) {
			return;
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		subscribeNoticeMapper.update(
				null,
				new LambdaUpdateWrapper<SubscribeNotice>()
						.in(SubscribeNotice::getSubId, subIds)
						.set(SubscribeNotice::getSubStatus, "SUCCESS")
						.set(SubscribeNotice::getUpdated, (long) now));
	}

	public static boolean hasOpenId(SubscribeNotice row) {
		return row != null && StringUtils.hasText(row.getOpenId());
	}

	private static LambdaQueryWrapper<SubscribeNotice> basePendingQuery(long companyId, long goodsId) {
		return new LambdaQueryWrapper<SubscribeNotice>()
				.eq(SubscribeNotice::getCompanyId, companyId)
				.eq(SubscribeNotice::getRelId, goodsId)
				.eq(SubscribeNotice::getSubType, PresaleStartNoticeSubscribeRedisKeys.SUB_TYPE)
				.eq(SubscribeNotice::getSubStatus, "NO");
	}

	private void clearRedis(SubscribeNotice row) {
		if (row.getUserId() == null || row.getCompanyId() == null || row.getRelId() == null) {
			return;
		}
		String source = row.getSource() == null ? "wechat" : row.getSource();
		String redisKey =
				PresaleStartNoticeSubscribeRedisKeys.hashKey(source, row.getCompanyId(), row.getRelId());
		sharedStringRedisTemplate.opsForHash().delete(redisKey, String.valueOf(row.getUserId()));
	}
}
