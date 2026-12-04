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
 * 仅 OpenAPI 文档；删除客服请求体（@FlexibleBody(required=false) Map；query/表单参数与 body 恒合并，body 覆盖）。仅读取 account，未知键忽略。
 * account：PHP 真值必填（null/false/0/空串/「0」/空集合 → 422「更改的账号必填」原文如此）；trim 后作微信 kf_account。
 * 副作用：调微信 kfaccount/del（**errcode!=0 仅记日志仍返回成功**；WxErrorException → 422「调用微信客服接口失败: {微信errmsg}」）。
 */
@Schema(name = "WechatKfDeleteBody")
public class WechatKfDeleteBodyDoc {

	@Schema(description = "客服账号（完整 kf_account，如 前缀@公众号微信号；PHP 真值必填，trim）", requiredMode = Schema.RequiredMode.REQUIRED, example = "test1@gh_demo12345678")
	public String account;
}
