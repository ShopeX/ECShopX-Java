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
 * 仅 OpenAPI 文档；添加客服请求（**multipart/form-data**：@RequestParam MultipartFile avatar + @FlexibleBody Map；query/表单参数与 body 恒合并）。
 * wx_name：客服微信号前缀（trim；**无必填校验**，null → 空串）；最终 kf_account = wx_name@公众号alias。
 * nick：客服昵称（trim，null → 空串，无必填校验）。avatar：头像文件 part（可选；非空但 size≤0/读写失败 → 422「上传头像失败」；临时文件用后即删）。
 * 前置：绑定校验（400/400001 见失败清单）；公众号 alias 空白 → 422「当前公众号未设置微信号，请先设置微信号」。
 * 副作用链：微信 kfaccount/add（errcode!=0 → created=false **跳过后续仍返回成功**）→ inviteworker（errcode!=0 仅日志）→ 头像上传（失败 → 422）。
 */
@Schema(name = "WechatKfCreateBody")
public class WechatKfCreateBodyDoc {

	@Schema(description = "客服微信号前缀（trim；无必填校验；拼 kf_account=wx_name@公众号alias）", example = "test1")
	public String wx_name;

	@Schema(description = "客服昵称（trim；无必填校验，null → 空串）", example = "示例客服")
	public String nick;

	@Schema(description = "头像文件（可选 part；size≤0/读写失败 → 422「上传头像失败」）", type = "string", format = "binary")
	public String avatar;
}
