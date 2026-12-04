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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；默认排班根 Map 的值（写入侧恒 {typeId:字符串}；读取为存储数据解析——JSON 或 PHP 序列化，
 * 历史数据可能含 type_id 等别名键，运行时透传）。
 */
@Schema(name = "DefaultWorkShiftGetInner")
public class DefaultWorkShiftGetInnerDoc {

	@Schema(description = "班次类型 ID（**写入侧字符串**（-1=休息）；历史数据可能为数字）", example = "2")
	public Object typeId;

	@Schema(description = "【条件键：历史数据】类型 ID 别名键（读取侧兼容）", example = "2")
	public Object type_id;
}
