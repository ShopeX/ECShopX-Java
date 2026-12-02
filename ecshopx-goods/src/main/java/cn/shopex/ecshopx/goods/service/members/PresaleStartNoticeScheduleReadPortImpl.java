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

package cn.shopex.ecshopx.goods.service.members;

import cn.shopex.ecshopx.common.goods.PresaleStartNoticeScheduleReadPort;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.util.OptionalInt;
import org.springframework.stereotype.Service;

@Service
public class PresaleStartNoticeScheduleReadPortImpl implements PresaleStartNoticeScheduleReadPort {

	private static final String PRESALE_TYPE_DEPOSIT = "deposit";

	private final GoodsPresaleConfigRepository presaleConfigRepository;

	public PresaleStartNoticeScheduleReadPortImpl(GoodsPresaleConfigRepository presaleConfigRepository) {
		this.presaleConfigRepository = presaleConfigRepository;
	}

	@Override
	public OptionalInt resolveScheduledSaleStartEpoch(long companyId, long goodsId) {
		if (companyId <= 0L || goodsId <= 0L) {
			return OptionalInt.empty();
		}
		GoodsPresaleConfig config = presaleConfigRepository.findByCompanyAndGoods(companyId, goodsId);
		if (config == null
				|| !Boolean.TRUE.equals(config.getEnabled())
				|| !"running".equals(config.getEndStatus())) {
			return OptionalInt.empty();
		}
		Integer saleStart =
				PRESALE_TYPE_DEPOSIT.equals(config.getPresaleType())
						? config.getDepositStart()
						: config.getFullStart();
		if (saleStart == null || saleStart <= 0) {
			return OptionalInt.empty();
		}
		return OptionalInt.of(saleStart);
	}
}