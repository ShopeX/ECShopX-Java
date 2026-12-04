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


package cn.shopex.ecshopx.superadmin.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；公告详情成功信封（标准 ApiResult）。data 双形态：公告行（恒 7 键）或 **[]**
 * （notice_id 非纯数字/超 Long 范围/记录不存在——selectById 直查**无公司过滤（平台级公告）**）。
 * 只读，无写副作用；**本端点无 @Activated**；类级 @ShopLog。
 */
@Schema(name = "SuperAdminNoticeInfoSuccessEnvelope")
public class SuperAdminNoticeInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "公告行（7 键）或 []（非法 ID/不存在）",
			oneOf = {SuperAdminNoticeRowDoc.class, java.util.List.class})
	public Object data;
}
