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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存信任登录状态成功信封（**标准 ApiResult**，{@code ApiResult.ok(boolean)}，
 * TrustLoginController.saveStatusSetting:119）。data 为布尔：true=已保存；
 * **false=校验失败（loginversion 缺失/非 standard|touch、type 缺失/行查无）仍走 200 成功信封**。
 * 证据：{@code AdminTrustLoginListService.saveStatusSetting}（:120-184）——更新行既有键 + extra_config merge + apple 校验 +
 * persistConfig Redis 写回。失败（均嵌入 422）：Apple extra_config 格式错误 / Apple 保存失败：请填写完整 private_key（.p8 PEM）/
 * Apple 保存失败：extra_config 需包含 team_id 与 key_id / 信任登录配置初始化失败。
 * 副作用：Redis loadMergeAndPersist + 配置写回。@Activated(routeAlias="member.trustlogin.setting")；PUT/POST 共享同一方法。
 */
@Schema(name = "MembersTrustLoginSettingSuccessEnvelope")
public class MembersTrustLoginSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（true=已保存；false=loginversion/type 缺失或行查无）", example = "true")
	public Boolean data;
}