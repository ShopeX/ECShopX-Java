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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户积分规则详情成功信封（**标准 ApiResult**，PointMemberRuleController.info:87）。
 * data = 积分规则对象（14 键上限，见 PointMemberRuleData）：12 键模板 + Redis 覆盖 + 控制器兜底
 * access/include_freight + 恒追加 popularize_commission_type。**恒对象，无 [] 形态**。
 * country_code 缺省 zh-CN（query，空白归 zh-CN；name 语言切片）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="point.member.rule.info")。
 */
@Schema(name = "PointMemberRuleInfoSuccessEnvelope")
public class PointMemberRuleInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "积分规则（14 键上限）")
	public PointMemberRuleDataDoc data;
}