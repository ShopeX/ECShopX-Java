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
 * 仅 OpenAPI 文档；新增会员签到活动业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsMemberSigninActivityCreateBizFailData")
public class PromotionsMemberSigninActivityCreateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：活动名称不合法（空白/＞50 字符）/ 活动时间不合法（缺失/非整数/begin>end/begin<now）/"
							+ " 活动时间与已有活动冲突（本公司区间重叠含边界）/ 请至少配置一个阶梯奖励 / 阶梯配置不合法（非对象/tier_count 越界）/"
							+ " 阶梯累计次数不可重复 / 每个阶梯至少配置积分或优惠券 / 阶梯优惠券无效或库存不足（查无/kq_status≠0/已过期/库存≤已发放）",
			example = "活动时间与已有活动冲突")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}