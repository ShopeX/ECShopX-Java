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
 * 仅 OpenAPI 文档；用户积分规则设置成功信封（**标准 ApiResult**，PointMemberRuleController.save:96）。
 * data = 保存后重读积分规则（PointMemberRuleReadService.getPointRule；12 键模板 + Redis 覆盖 + name 语言覆盖；
 * **本端点无控制器 access/include_freight 兜底、无 popularize_commission_type 追加**——与详情端点不同；
 * Redis 已含 save 合并键，toggle 归一字符串）。
 * 副作用：Redis 写 memeberpoint:rule:{companyId}（旧规则+入参 putAll 合并）+ name 语言覆盖键；
 * **双积分开关非全开 → 关闭推广积分佣金**（popularizeConfig commission_type=point 时改 money）；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="point.member.rule.save")。
 */
@Schema(name = "PointMemberRuleSaveSuccessEnvelope")
public class PointMemberRuleSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后积分规则（12 键模板 + Redis 合并键；无 popularize_commission_type）")
	public PointMemberRuleDataDoc data;
}