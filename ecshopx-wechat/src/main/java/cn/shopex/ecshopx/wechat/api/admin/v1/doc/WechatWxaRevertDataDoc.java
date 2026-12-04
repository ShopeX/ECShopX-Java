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
 * 仅 OpenAPI 文档；回退版本成功 data（恒 1 键 message）。
 * message=null 的情形：wxaAppId 缺失/空白/"0"（不调微信直接成功）；微信调用抛任何异常（client catch-all → null）；errcode 为 87011/87012/-1 之外的非 0 值。
 * message=微信响应对象：errcode=0（含响应无 errcode 键）。
 */
@Schema(name = "WechatWxaRevertData")
public class WechatWxaRevertDataDoc {

	@Schema(description = "微信回退响应（errcode=0 时整体透传；no-op/异常吞掉/其他非 0 errcode → null）", nullable = true)
	public WechatWxaRevertMessageDoc message;
}
