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


package cn.shopex.ecshopx.ali.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；小程序码失败 data（message + status_code **固定 422**；HTTP 仍 200；类级 DINGO_FIXED——ResourceException 与 BadRequestException 均 422）。
 * 文案：当前账号未配置支付宝小程序（appid+私钥均空）/ ApiSignMethod 类型错误（非 key/cert）/ 缓存写入失败 / 分享参数序列化失败 / 支付宝返回为空 / 支付宝未返回小程序码地址 / 支付宝小程序码创建失败（SDK 异常缺省或 resp.msg 动态透传，code≠10000）。
 */
@Schema(name = "AliQrcodeBizFailData")
public class AliQrcodeBizFailDataDoc {

	@Schema(description = "错误文案（固定或支付宝动态 msg）", example = "当前账号未配置支付宝小程序")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（DINGO_FIXED；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
