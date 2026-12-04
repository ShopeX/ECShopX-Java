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
 * 仅 OpenAPI 文档；客服列表参数/业务失败 data（message + status_code，无 code 键；HTTP 仍 200）。未绑定分支嵌入 400。
 */
@Schema(name = "WechatKfListBizFailData")
public class WechatKfListBizFailDataDoc {

	@Schema(description = "错误文案：当前账号未绑定公众号或小程序，请先授权绑定（appid 空白，嵌入 400）/ 微信接口返回为空 / {微信errmsg}（getkflist errcode!=0，errmsg 空时「微信获取客服列表失败」）", example = "微信接口返回为空")
	public String message;

	@Schema(description = "嵌入状态码（422 缺省；未绑定分支 400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
