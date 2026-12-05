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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企业微信登录失败 data（BadRequest → DINGO_400 嵌入 400；HTTP 仍 200）。
 * 文案：请求体不能为空 / 缺少name参数，登录失败! / 导购登陆失败！（code 空白/jscode2session 失败/会话写失败）/ 当前状态不允许普通登录!（show 非 truthy）/ 导购登陆解析失败！（userid/session_key 缺失）/ 转换导购工号错误! / 没有您的导购信息! / 当前账号无权限 / 请在后台为当前导购添加店铺。
 */
@Schema(name = "CompanysWorkWechatLoginParam400Data")
public class CompanysWorkWechatLoginParam400DataDoc {

	@Schema(description = "错误文案（九种固定）", example = "导购登陆失败！")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
