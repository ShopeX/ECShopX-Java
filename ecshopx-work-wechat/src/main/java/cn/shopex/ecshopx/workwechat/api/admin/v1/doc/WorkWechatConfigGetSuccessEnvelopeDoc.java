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
 * 仅 OpenAPI 文档；获取企业微信配置成功信封（标准 ApiResult）。
 * 只读 Redis + 最新校验文件名查询；随机 token/aes_key 仅回显不落库；无写副作用；GET 不触发类级 @ShopLog。
 * @Activated(routeAlias="workwechat.config.info")；类级 DINGO/DINGO_422/unauthorized=true。
 */
@Schema(name = "WorkWechatConfigGetSuccessEnvelope")
public class WorkWechatConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "企业微信配置（默认空结构或 Redis 透传 + 补键）")
	public WorkWechatConfigGetDataDoc data;
}
