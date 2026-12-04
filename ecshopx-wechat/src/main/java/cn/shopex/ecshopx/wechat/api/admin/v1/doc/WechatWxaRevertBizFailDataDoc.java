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
 * 仅 OpenAPI 文档；回退版本参数/微信业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 */
@Schema(name = "WechatWxaRevertBizFailData")
public class WechatWxaRevertBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ 现网已经在灰度发布，不能进行版本回退（errcode 87011）/ 该版本不能回退（errcode 87012）/ 微信系统错误（errcode -1）", example = "该版本不能回退")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
