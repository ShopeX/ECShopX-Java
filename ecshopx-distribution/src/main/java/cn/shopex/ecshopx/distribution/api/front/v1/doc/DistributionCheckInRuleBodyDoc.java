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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；验证进店规则 JSON 请求体（@FlexibleBody required=false Map，唯一读取键 work_userid）。证据：DistributorController.resolveWorkUseridFromBody（toString+trim，空白 → null）。work_userid 非空 → 企微导购分支；否则会员绑定导购分支（须登录 user_id>0）。
 */
@Schema(name = "DistributionCheckInRuleBody")
public class DistributionCheckInRuleBodyDoc {

	@Schema(description = "企微导购 userid（非空走导购分支；缺省走会员绑定分支）", example = "zhangsan")
	public String work_userid;
}
