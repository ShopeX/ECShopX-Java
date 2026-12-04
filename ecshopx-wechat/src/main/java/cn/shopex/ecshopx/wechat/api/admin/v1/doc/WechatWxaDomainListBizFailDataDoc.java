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
 * 仅 OpenAPI 文档；获取域名参数失败 data（message + status_code，无 code 键；HTTP 仍 200）。
 * **未绑定分支嵌入 status_code=400001**（BadRequestException(msg,400001)，代码原样把业务码作嵌入状态码）。
 */
@Schema(name = "WechatWxaDomainListBizFailData")
public class WechatWxaDomainListBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（422）/ 小程序未绑定，请重新绑定（嵌入 400001）", example = "小程序未绑定，请重新绑定")
	public String message;

	@Schema(description = "嵌入状态码（422 / **400001**；HTTP 仍为 200）", example = "400001")
	public Integer status_code;
}
