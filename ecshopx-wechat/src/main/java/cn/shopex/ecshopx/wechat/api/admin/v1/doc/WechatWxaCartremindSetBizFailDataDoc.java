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
 * 仅 OpenAPI 文档；购物车提醒保存参数失败 data（message + status_code，无 code 键；HTTP 仍 200）。嵌入 422/400 多态。
 */
@Schema(name = "WechatWxaCartremindSetBizFailData")
public class WechatWxaCartremindSetBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（422）/ 提醒内容必填（键缺失/body null/开启空内容 400/纯 ASCII 超 100 字节 422）/ 提醒内容长度最大100字符（含非 ASCII 超 100 字节，嵌入 400）", example = "提醒内容必填")
	public String message;

	@Schema(description = "嵌入状态码（422/400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
