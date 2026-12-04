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


package cn.shopex.ecshopx.supplier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；供应商时间对象（PHP Carbon 序列化风格）：date=yyyy-MM-dd HH:mm:ss.微秒（Asia/Shanghai），
 * timezone_type 恒 3，timezone 恒 PRC；源值 null → 整个时间键为 null。
 */
@Schema(name = "SupplierCheckTime")
public class SupplierCheckTimeDoc {

	@Schema(description = "时间串（yyyy-MM-dd HH:mm:ss.SSSSSS，Asia/Shanghai）", example = "2026-12-04 10:00:00.000000")
	public String date;

	@Schema(description = "时区类型，恒 3", example = "3")
	public Integer timezone_type;

	@Schema(description = "时区名，恒 PRC", example = "PRC")
	public String timezone;
}
