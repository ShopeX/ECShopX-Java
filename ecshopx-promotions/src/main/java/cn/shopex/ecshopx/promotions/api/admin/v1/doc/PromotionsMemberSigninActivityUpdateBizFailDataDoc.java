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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑会员签到活动业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsMemberSigninActivityUpdateBizFailData")
public class PromotionsMemberSigninActivityUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：活动不存在（id+company 查无）/ 活动已结束，不可编辑（display_status=ended）/"
							+ " 活动配置已被他人修改，请刷新后重试（**config_version 缺失/＜1 时为本 422 形态**；版本不等/UPDATE 0 行 → 真实 409）/"
							+ " 活动名称不合法 / 活动时间不合法（缺失/非整数/begin>end/进行中或未开始 begin<now/进行中 end<now）/"
							+ " 活动时间与已有活动冲突（排除自身）/ 请至少配置一个阶梯奖励 / 阶梯配置不合法 / 阶梯累计次数不可重复 /"
							+ " 每个阶梯至少配置积分或优惠券 / 阶梯优惠券无效或库存不足",
			example = "活动已结束，不可编辑")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}