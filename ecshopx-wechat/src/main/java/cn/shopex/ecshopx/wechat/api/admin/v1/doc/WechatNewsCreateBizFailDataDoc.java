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
 * 仅 OpenAPI 文档；创建图文参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatNewsCreateBizFailData")
public class WechatNewsCreateBizFailDataDoc {

	@Schema(description = "错误文案：当前账号未绑定公众号，请先绑定公众号（appid 空或根非对象复用文案）/ 请填写图文参数（根 null/body 缺失或 PHP 假值/元素非对象）/ 最多添加8个图文 / 请填写完整的图文消息（四必填任一空白）/ 微信接口调用失败（响应空/非法 JSON/media_id 缺失空白）/ {微信errmsg}（errcode!=0）/ {异常message}（WxErrorException）", example = "请填写完整的图文消息")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
