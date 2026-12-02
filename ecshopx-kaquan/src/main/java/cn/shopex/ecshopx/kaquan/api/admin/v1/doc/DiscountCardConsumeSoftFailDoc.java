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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；兑换券核销**软失败**信封（HTTP 200 标准 ApiResult，业务码仍 200）。
 * 证据：{@code DiscountCardController.consumeExCard} catch ResourceException →
 * {@code DiscountCardConsumeExCardFacadeService.buildSoftFailDistributors}：
 * 券行不存在或 status≠10 → 重抛 Resource「核销码不存在或有误，请检查」（走全局 Dingo 包装 422，见 BizFail）；
 * 否则返回 {status:false, message:原异常文案, distributors:可选店铺载荷}。事务已回滚。
 * distributors 载荷：券模板不存在 → {list:[],total_count:0}；券面 distributor_id CSV 为空 → is_all 全量店铺
 * （{@code DistributorEasyListQueryService.buildEasyList} page=1/pageSize=0 不限页）+ 首位平台自营占位行（is_center=true），
 * total_count=店铺数+1；CSV 非空 → 按 distributorIds 过滤的普通店铺行。
 * 可软失败文案：兑换券类型错误 / 兑换码错误 / 兑换券核销失败，该兑换券未到使用日期 / 兑换券核销失败，该兑换券已过期 /
 * 兑换券核销失败，店铺错误 / 兑换券核销失败，请稍后重试 / 未授权手机号，请授权 / 商品库存不足 / 企业id必填 / 用户id必填 /
 * 用户兑换券id必填 / 订单商品不能为空。
 */
@Schema(
		name = "DiscountCardConsumeSoftFail",
		description = "核销软失败（HTTP 200 标准 ApiResult，data.status=false + message + distributors 可选店铺列表；事务已回滚）")
public class DiscountCardConsumeSoftFailDoc {

	@Schema(description = "业务码，固定 200（软失败仍走 ApiResult.ok）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "软失败详情")
	public DiscountCardConsumeSoftFailDataDoc data;

	@Schema(name = "DiscountCardConsumeSoftFailData")
	public static class DiscountCardConsumeSoftFailDataDoc {

		@Schema(description = "核销失败固定 false", example = "false")
		public Boolean status;

		@Schema(
				description =
						"失败文案（原 ResourceException 消息，如：兑换码错误 / 兑换券核销失败，店铺错误 / 兑换券核销失败，该兑换券已过期 / "
								+ "未授权手机号，请授权 / 商品库存不足 等）",
				example = "兑换券核销失败，店铺错误")
		public String message;

		@Schema(description = "可选核销店铺载荷")
		public DiscountCardConsumeDistributorsDoc distributors;
	}

	@Schema(name = "DiscountCardConsumeDistributors")
	public static class DiscountCardConsumeDistributorsDoc {

		@ArraySchema(
				schema =
						@Schema(
								oneOf = {
									DiscountCardConsumeShopSelfRowDoc.class,
									DiscountCardConsumeShopEasyRowDoc.class
								}),
				arraySchema =
						@Schema(
								description =
										"店铺列表：is_all 分支首位为平台自营占位行（74 键，is_center=true），其余为普通店铺行（13 键）；"
										+ "指定店铺分支仅普通店铺行；券模板不存在时为空数组"))
		public List<Object> list;

		@Schema(description = "店铺总数（is_all 分支含占位行 +1；券模板不存在时 0）", example = "2")
		public Integer total_count;
	}
}