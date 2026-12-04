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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业微信配置成功 data。
 * 来源：Redis workwechat:config:{sha1(companyId)}；缺失 → 默认空结构（avatar_url/bg_avatar_url/corpid 空串 + agents 4 子对象）；非法 JSON → {} 再补 agents.dianwu 占位与 avatar 默认。
 * avatar_url/bg_avatar_url 缺席/null → 空串；Redis 配置其余键（如 show）原样透传。
 */
@Schema(name = "WorkWechatConfigGetData")
public class WorkWechatConfigGetDataDoc {

	@Schema(description = "头像 URL（缺席/null → 空串）", example = "")
	public String avatar_url;

	@Schema(description = "背景头像 URL（缺席/null → 空串）", example = "")
	public String bg_avatar_url;

	@Schema(description = "企业微信 corpid（未配置空串）", example = "ww1234567890abcdef")
	public String corpid;

	@Schema(description = "4 应用配置")
	public WorkWechatConfigGetAgentsDoc agents;
}
