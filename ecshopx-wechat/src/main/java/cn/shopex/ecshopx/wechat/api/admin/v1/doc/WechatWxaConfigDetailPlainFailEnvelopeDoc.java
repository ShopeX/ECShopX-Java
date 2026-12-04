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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取上架配置 @Activated 失败信封（**本方法/类均无 @DingoResponse → GlobalExceptionHandler 走非 Dingo 分支：真实 HTTP 500 标准 ApiResult {code:500,msg}**，非嵌入 200）。
 */
@Schema(name = "WechatWxaConfigDetailPlainFailEnvelope")
public class WechatWxaConfigDetailPlainFailEnvelopeDoc {

	@Schema(description = "业务码，固定 500（真实 HTTP 500）", example = "500")
	public Integer code;

	@Schema(description = "错误文案：您没有操作权限【wechat.wxa.config.detail】 / 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加", example = "未激活")
	public String msg;
}
