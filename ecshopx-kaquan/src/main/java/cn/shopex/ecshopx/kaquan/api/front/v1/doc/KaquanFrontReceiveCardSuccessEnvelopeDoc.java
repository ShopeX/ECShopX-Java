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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 领取优惠券成功信封（标准 ApiResult，front UserDiscountController.receiveCard）。
 * 证据：{@code UserDiscountReceiveCardService.receiveCard}（@Transactional READ_COMMITTED，卡券行 FOR UPDATE 锁，ECX-10897 防超发）
 * → 控制器包层 data={status:{code,dm_card_code,total_lastget_num,lastget_num}}。
 * code=新券码（32 字符集随机去重）；dm_card_code 仅 dmcrm 来源且大润发 CRM 开启时非空；
 * total_lastget_num=max(0,quantity−总已领)；lastget_num=max(0,get_limit−个人已领)。
 * 失败一律 ResourceException 嵌入 422（见 KaquanFrontReceiveCardBizFailEnvelope），无软失败形态。
 */
@Schema(name = "KaquanFrontReceiveCardSuccessEnvelope")
public class KaquanFrontReceiveCardSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "领取结果（双层包裹）")
	public KaquanFrontReceiveCardWrapDoc data;

	@Schema(name = "KaquanFrontReceiveCardWrap")
	public static class KaquanFrontReceiveCardWrapDoc {

		@Schema(description = "领取状态 4 键")
		public KaquanFrontReceiveCardStatusDoc status;
	}

	@Schema(name = "KaquanFrontReceiveCardStatus")
	public static class KaquanFrontReceiveCardStatusDoc {

		@Schema(description = "新领取券码（随机去重生成）", example = "ABCD2345EFGH")
		public String code;

		@Schema(description = "大润发 CRM 券码（仅 source_type=dmcrm 且 CRM 开启时非空；否则空串）", example = "")
		public String dm_card_code;

		@Schema(description = "剩余总库存（max(0, quantity − 总已领数)）", example = "96")
		public Integer total_lastget_num;

		@Schema(description = "个人剩余可领（max(0, get_limit − 个人已领数)）", example = "0")
		public Integer lastget_num;
	}
}