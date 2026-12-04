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
 * 仅 OpenAPI 文档；提交审核微信业务失败 data（message + status_code=嵌入原值，无 code 键；HTTP 仍 200）。
 * submit_audit 响应 errcode>0 且 ≠85009 → BadRequest(errmsg 缺省「微信审核提交失败」,400)；modify_domain/getcategory WxError → -1 嵌入 500「微信系统繁忙, 请稍后重试」/其他 errmsg+errcode 原值；40001/40014/41001/42001 → 真实 401。
 * **失败时 weapp audit_status=2 预写行不回滚**。
 */
@Schema(name = "WechatWxaSubmitReviewWxFailData")
public class WechatWxaSubmitReviewWxFailDataDoc {

	@Schema(description = "错误文案：微信审核提交失败（submit_audit errmsg 缺省）/ 微信 errmsg 原文 / 微信系统繁忙, 请稍后重试（errcode -1）", example = "微信审核提交失败")
	public String message;

	@Schema(description = "嵌入状态码：400（submit_audit 业务失败）/ 500（errcode -1）/ 微信 errcode 原值（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
