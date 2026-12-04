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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传菜单 multipart 请求（file part 必填）。
 * file 缺失/空/无文件名 → 类级 DINGO_422 → HTTP 200 {data:{message:"请上传菜单文件",status_code:422}}；
 * 非法 JSON → 控制器直接 200 {data:{message:"菜单文件不是合法 JSON，无法解析为数组",status_code:422}}；
 * 根非数组 → 200 同形态「菜单文件 JSON 根节点须为 JSON 数组」；行非对象 → 422「菜单数据须为 JSON 对象数组」。
 * **副作用（@Transactional）：文件中出现的 version 集合 → 先删该版本全部平台菜单（company_id=0）+ rel_type + 各语言译文，
 * 再逐行重插（新 ID=全表 max+1，pid 按文件内映射）**；is_show 假值行追加隐藏审计日志；成功后写操作员日志（失败静默）。
 */
@Schema(name = "ShopmenuBorderUploadBody")
public class ShopmenuBorderUploadBodyDoc {

	@Schema(description = "菜单 JSON 文件（内容=对象数组，行结构见 ShopmenuBorderUploadFileRow；UTF-8）",
			type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED)
	public String file;
}
