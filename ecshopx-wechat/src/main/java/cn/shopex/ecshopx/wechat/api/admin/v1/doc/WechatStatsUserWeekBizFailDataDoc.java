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
 * 仅 OpenAPI 文档；最近七天用户数据参数/业务失败 data（message + status_code，无 code 键；HTTP 仍 200）。
 * status_code：未绑定 400；微信 errcode=-1 → 500「微信系统繁忙, 请稍后重试」；其他 errcode → **嵌入码=微信 errcode 原值**。
 */
@Schema(name = "WechatStatsUserWeekBizFailData")
public class WechatStatsUserWeekBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（422）/ 当前账号未绑定公众号或小程序，请先授权绑定（400）/ 微信系统繁忙, 请稍后重试（errcode=-1 → 500）/ {微信errmsg}（其他 errcode → 嵌入该 errcode）/ 微信接口请求失败（422）", example = "当前账号未绑定公众号或小程序，请先授权绑定")
	public String message;

	@Schema(description = "嵌入状态码（422/400/500/微信 errcode 原值；HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
