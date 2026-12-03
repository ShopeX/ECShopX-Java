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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；直播回放列表业务/参数失败 data（message + status_code 422，无 code 键、无 fieldErrors 输出）。
 */
@Schema(name = "PromotionsLiveRoomListBizFailData")
public class PromotionsLiveRoomListBizFailDataDoc {

	@Schema(
			description =
					"错误文案：获取列表出错.（本地化；wxapp_id 与 template_name 均空白 / page 缺失・非整数・＜1 / pageSize 缺失・非整数・＜1・**＞10**）/"
							+ " 未绑定小程序,稍后配置（template_name 查 weapp 无行或 appid 空，硬编码）/ 微信 errcode≠0 → errmsg 透传（缺省「微信直播接口错误」）/"
							+ " WxErrorException → 微信错误 message / 微信接口返回无法解析 / 请求体序列化失败",
			example = "获取列表出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}