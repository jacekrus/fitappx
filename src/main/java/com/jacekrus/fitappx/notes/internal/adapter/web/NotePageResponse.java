package com.jacekrus.fitappx.notes.internal.adapter.web;

import java.util.List;

record NotePageResponse(List<NoteResponse> items, int offset, int limit) {}
